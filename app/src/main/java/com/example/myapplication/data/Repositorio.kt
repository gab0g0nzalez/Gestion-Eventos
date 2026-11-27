package com.example.myapplication.data

import android.content.Context
import com.example.myapplication.data.remote.ErroresRed
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import com.example.myapplication.data.remote.EventosApi
import com.example.myapplication.data.remote.LoginRequest
import com.example.myapplication.data.remote.OportunidadesApi
import com.example.myapplication.data.remote.RegistroRequest
import com.example.myapplication.data.remote.RespuestaRequest
import com.example.myapplication.data.remote.ServiciosRemotos
import com.example.myapplication.data.remote.UsuariosApi
import com.example.myapplication.domain.Alerta
import com.example.myapplication.domain.Alertas
import com.example.myapplication.domain.Fechas
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Resultado de un intento de eliminación: se bloquea si otros registros dependen del elemento. */
sealed interface Eliminacion {
    data object Realizada : Eliminacion
    data class Bloqueada(val motivo: String) : Eliminacion
}

/** Resultado de iniciar sesión o registrarse contra usuarios-service. */
sealed interface ResultadoAuth {
    data object Ok : ResultadoAuth
    data object CredencialesInvalidas : ResultadoAuth
    data object CorreoDuplicado : ResultadoAuth
    data class ErrorRed(val mensaje: String) : ResultadoAuth
}

/**
 * Punto único de acceso a datos. Los ViewModels no hablan directamente con Retrofit ni con Room.
 *
 * - La fuente de verdad son los microservicios (usuarios, eventos y oportunidades).
 * - Room funciona como caché: la UI siempre observa Room y [sincronizar] la refresca desde el servidor,
 *   tras cada escritura y cada pocos segundos mientras la app está abierta (casi tiempo real).
 * - Si una operación falla, se publica un mensaje en [mensajes] y la app sigue mostrando la caché.
 */
class Repositorio(
    private val dao: AppDao,
    private val usuariosApi: UsuariosApi,
    private val eventosApi: EventosApi,
    private val oportunidadesApi: OportunidadesApi,
    private val sesion: SesionStore
) {
    private val sesionId = MutableStateFlow(sesion.leer())
    private val candado = Mutex()

    private val _mensajes = MutableSharedFlow<String>(extraBufferCapacity = 16)

    /** Errores de red o del servidor para mostrar al usuario (Toast/Snackbar). */
    val mensajes: SharedFlow<String> = _mensajes.asSharedFlow()

    private val _serviciosSinConexion = MutableStateFlow<List<String>>(emptyList())

    /** Servicios que no respondieron en la última sincronización (con el motivo), para avisar al usuario. */
    val serviciosSinConexion: StateFlow<List<String>> = _serviciosSinConexion.asStateFlow()

    private val _conectado = MutableStateFlow(true)

    /** false cuando la última sincronización no pudo comunicarse con los servicios. */
    val conectado: StateFlow<Boolean> = _conectado.asStateFlow()

    companion object {
        private const val PREFS = "sesion_crm"

        @Volatile
        private var instancia: Repositorio? = null

        fun obtener(context: Context): Repositorio {
            instancia?.let { return it }
            return synchronized(this) {
                instancia ?: crear(context).also { instancia = it }
            }
        }

        private fun crear(context: Context): Repositorio {
            val app = context.applicationContext
            return Repositorio(
                AppDatabase.obtener(app).appDao(),
                ServiciosRemotos.usuarios,
                ServiciosRemotos.eventos,
                ServiciosRemotos.oportunidades,
                SharedPrefsSesionStore(app.getSharedPreferences(PREFS, Context.MODE_PRIVATE))
            )
        }
    }

    /**
     * Carga los datos de demostración (SeedData) cuando la caché está vacía o no tiene oportunidades,
     * para poder probar la app sin servidor. Si los microservicios responden, la sincronización los reemplaza.
     */
    suspend fun sembrarSiVacio() {
        if (dao.contarUsuarios() == 0 || dao.contarOportunidades() == 0) SeedData.cargar(dao)
    }

    // ---------- Sincronización ----------

    /**
     * Descarga los datos de cada microservicio y reemplaza esa parte de la caché. Los tres servicios se
     * consultan por separado: si uno no responde, los otros se actualizan igual y [serviciosSinConexion]
     * dice cuál falló. Devuelve true solo si respondieron los tres.
     */
    suspend fun sincronizar(): Boolean = candado.withLock {
        val fallos = java.util.Collections.synchronizedList(mutableListOf<String>())

        suspend fun intentar(nombre: String, bloque: suspend () -> Unit) {
            try {
                bloque()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fallos += "$nombre (${ErroresRed.mensaje(e)})"
            }
        }

        coroutineScope {
            val usuarios = async {
                intentar("usuarios-service") {
                    dao.reemplazarUsuarios(usuariosApi.listar().map { it.aEntidad() })
                }
            }
            val catalogo = async {
                intentar("eventos-service") {
                    coroutineScope {
                        val organizaciones = async { eventosApi.organizaciones() }
                        val eventos = async { eventosApi.eventos() }
                        val contactos = async { eventosApi.contactos() }
                        dao.reemplazarCatalogo(organizaciones.await(), eventos.await(), contactos.await())
                    }
                }
            }
            val gestion = async {
                intentar("oportunidades-service") {
                    coroutineScope {
                        val oportunidades = async { oportunidadesApi.oportunidades() }
                        val seguimientos = async { oportunidadesApi.seguimientos() }
                        val propuestas = async { oportunidadesApi.propuestas() }
                        val historial = async { oportunidadesApi.historial() }
                        val resultados = async { oportunidadesApi.resultados() }
                        val evidencias = async { oportunidadesApi.evidencias() }
                        dao.reemplazarGestion(
                            oportunidades.await(), seguimientos.await(), propuestas.await(),
                            historial.await(), resultados.await(), evidencias.await()
                        )
                    }
                }
            }
            usuarios.await(); catalogo.await(); gestion.await()
        }
        _serviciosSinConexion.value = fallos.toList()
        _conectado.value = fallos.isEmpty()
        fallos.isEmpty()
    }

    /** Ejecuta una llamada remota; si falla, avisa al usuario y devuelve null. Tras un éxito refresca la caché. */
    private suspend fun <T> escribir(llamada: suspend () -> T): T? {
        val resultado = try {
            llamada()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _mensajes.tryEmit(ErroresRed.mensaje(e))
            return null
        }
        sincronizar()
        return resultado
    }

    // ---------- Sesión ----------

    fun sesionIniciada(): Boolean = sesionId.value >= 0

    fun usuarioActual(): Flow<UsuarioEntity?> =
        sesionId.flatMapLatest { id -> if (id < 0) flowOf(null) else dao.observarUsuario(id) }

    suspend fun iniciarSesion(correo: String, clave: String): ResultadoAuth = try {
        val usuario = usuariosApi.login(LoginRequest(correo.trim(), clave))
        entrar(usuario.aEntidad())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        when {
            e is retrofit2.HttpException && e.code() == 401 -> ResultadoAuth.CredencialesInvalidas
            // Sin conexión con el servidor: se permite entrar con los usuarios de demostración
            e is java.io.IOException -> SeedData.buscar(correo, clave)?.let { entrar(it) }
                ?: ResultadoAuth.ErrorRed(ErroresRed.mensaje(e))
            else -> ResultadoAuth.ErrorRed(ErroresRed.mensaje(e))
        }
    }

    suspend fun registrarUsuario(
        nombre: String,
        correo: String,
        clave: String,
        area: String,
        zona: String
    ): ResultadoAuth = try {
        val usuario = usuariosApi.registro(RegistroRequest(nombre.trim(), correo.trim(), clave, area.trim(), zona.trim()))
        entrar(usuario.aEntidad())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        if (ErroresRed.esConflicto(e)) ResultadoAuth.CorreoDuplicado
        else ResultadoAuth.ErrorRed(ErroresRed.mensaje(e))
    }

    /** Guarda al usuario en la caché antes de abrir la sesión para que el perfil se vea de inmediato. */
    private suspend fun entrar(usuario: UsuarioEntity): ResultadoAuth {
        dao.cargarUsuarios(listOf(usuario))
        sesion.guardar(usuario.id)
        sesionId.value = usuario.id
        sincronizar()
        return ResultadoAuth.Ok
    }

    fun cerrarSesion() {
        sesion.borrar()
        sesionId.value = -1L
    }

    fun usuarioSesionId(): Long? = sesionId.value.takeIf { it >= 0 }

    // ---------- Lectura desde la caché ----------

    fun observarUsuarios(): Flow<List<UsuarioEntity>> = dao.observarUsuarios()
    fun observarEventos(): Flow<List<EventoEntity>> = dao.observarEventos()
    fun observarOrganizaciones(): Flow<List<OrganizacionEntity>> = dao.observarOrganizaciones()
    fun observarContactos(): Flow<List<ContactoEntity>> = dao.observarContactos()

    suspend fun obtenerEvento(id: Long): EventoEntity? = dao.obtenerEvento(id)

    fun observarResumenOportunidades(): Flow<List<OportunidadResumen>> = dao.observarResumen()
    fun observarOportunidadesEntidades(): Flow<List<OportunidadEntity>> = dao.observarTodasOportunidades()
    fun observarOportunidad(id: Long): Flow<OportunidadEntity?> = dao.observarOportunidad(id)
    suspend fun obtenerOportunidad(id: Long): OportunidadEntity? = dao.obtenerOportunidad(id)

    fun observarSeguimientos(oportunidadId: Long): Flow<List<SeguimientoEntity>> =
        dao.observarSeguimientos(oportunidadId)

    fun observarPropuestas(oportunidadId: Long): Flow<List<PropuestaEntity>> =
        dao.observarPropuestas(oportunidadId)

    fun observarHistorial(oportunidadId: Long): Flow<List<HistorialEntity>> =
        dao.observarHistorial(oportunidadId)

    fun observarResultado(oportunidadId: Long): Flow<ResultadoEntity?> = dao.observarResultado(oportunidadId)

    fun observarEvidencias(oportunidadId: Long): Flow<List<EvidenciaEntity>> = dao.observarEvidencias(oportunidadId)

    // ---------- Catálogos: crear y editar (id 0 = nuevo) ----------

    /** Devuelve true si el servidor guardó el evento. */
    suspend fun guardarEvento(evento: EventoEntity): Boolean = escribir {
        if (evento.id == 0L) eventosApi.crearEvento(evento) else eventosApi.actualizarEvento(evento.id, evento)
    } != null

    suspend fun guardarOrganizacion(organizacion: OrganizacionEntity): Boolean = escribir {
        if (organizacion.id == 0L) eventosApi.crearOrganizacion(organizacion)
        else eventosApi.actualizarOrganizacion(organizacion.id, organizacion)
    } != null

    suspend fun guardarContacto(contacto: ContactoEntity): Boolean = escribir {
        if (contacto.id == 0L) eventosApi.crearContacto(contacto) else eventosApi.actualizarContacto(contacto.id, contacto)
    } != null

    // ---------- Oportunidades ----------

    /** Devuelve el id asignado por el servidor, o null si no se pudo crear. */
    suspend fun crearOportunidad(oportunidad: OportunidadEntity, usuarioId: Long?): Long? =
        escribir { oportunidadesApi.crear(oportunidad, usuarioId) }?.id

    suspend fun editarOportunidad(oportunidad: OportunidadEntity, usuarioId: Long?): Boolean =
        escribir { oportunidadesApi.actualizar(oportunidad.id, oportunidad, usuarioId) } != null

    suspend fun cambiarEstado(id: Long, nuevo: EstadoOportunidad, usuarioId: Long?) {
        escribir { oportunidadesApi.cambiarEstado(id, nuevo, usuarioId) }
    }

    suspend fun cambiarPrioridad(id: Long, nueva: Prioridad, usuarioId: Long?) {
        escribir { oportunidadesApi.cambiarPrioridad(id, nueva, usuarioId) }
    }

    suspend fun asignarResponsable(id: Long, responsableId: Long?, usuarioId: Long?) {
        escribir { oportunidadesApi.asignarResponsable(id, responsableId, usuarioId) }
    }

    // ---------- Seguimientos, propuestas y resultados ----------

    suspend fun registrarSeguimiento(seguimiento: SeguimientoEntity, usuarioId: Long?): Boolean =
        escribir { oportunidadesApi.registrarSeguimiento(seguimiento.oportunidadId, seguimiento, usuarioId) } != null

    suspend fun registrarPropuesta(propuesta: PropuestaEntity, usuarioId: Long?): Boolean =
        escribir { oportunidadesApi.registrarPropuesta(propuesta.oportunidadId, propuesta, usuarioId) } != null

    suspend fun registrarRespuestaPropuesta(propuesta: PropuestaEntity, respuesta: String, usuarioId: Long?) {
        escribir { oportunidadesApi.responderPropuesta(propuesta.id, RespuestaRequest(respuesta), usuarioId) }
    }

    suspend fun guardarResultado(resultado: ResultadoEntity, usuarioId: Long?): Boolean =
        escribir { oportunidadesApi.guardarResultado(resultado.oportunidadId, resultado, usuarioId) } != null

    // ---------- Evidencias (fotos y documentos) ----------

    /** Sube un archivo al servidor. Devuelve true si quedó guardado. */
    suspend fun adjuntarEvidencia(
        oportunidadId: Long,
        nombre: String,
        tipoContenido: String,
        contenido: ByteArray,
        usuarioId: Long?
    ): Boolean = escribir {
        val cuerpo = contenido.toRequestBody(tipoContenido.toMediaTypeOrNull())
        val parte = MultipartBody.Part.createFormData("archivo", nombre, cuerpo)
        oportunidadesApi.subirEvidencia(oportunidadId, parte, usuarioId)
    } != null

    suspend fun eliminarEvidencia(id: Long, usuarioId: Long?): Boolean =
        escribir { oportunidadesApi.eliminarEvidencia(id, usuarioId) } != null

    // ---------- Eliminación ----------

    /** El servidor responde 409 si el elemento todavía tiene dependencias; se muestra su motivo. */
    private suspend fun eliminar(llamada: suspend () -> Unit): Eliminacion = try {
        llamada()
        sincronizar()
        Eliminacion.Realizada
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Eliminacion.Bloqueada(ErroresRed.mensaje(e))
    }

    suspend fun eliminarEvento(id: Long): Eliminacion = eliminar { eventosApi.eliminarEvento(id) }

    suspend fun eliminarOrganizacion(id: Long): Eliminacion = eliminar { eventosApi.eliminarOrganizacion(id) }

    suspend fun eliminarContacto(id: Long): Eliminacion = eliminar { eventosApi.eliminarContacto(id) }

    /** Elimina la oportunidad con su seguimiento, propuestas, historial y resultado. Devuelve true si se eliminó. */
    suspend fun eliminarOportunidad(id: Long): Boolean = escribir { oportunidadesApi.eliminar(id) } != null

    // ---------- Alertas ----------

    fun observarAlertas(): Flow<List<Alerta>> = combine(
        dao.observarTodasOportunidades(),
        dao.observarEventos(),
        dao.observarTodosSeguimientos(),
        dao.observarTodasPropuestas()
    ) { oportunidades, eventos, seguimientos, propuestas ->
        Alertas.calcular(Fechas.hoy(), oportunidades, eventos, seguimientos, propuestas)
    }
}
