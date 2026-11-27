package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.EstadoOportunidad
import com.example.myapplication.data.EvidenciaEntity
import com.example.myapplication.data.HistorialEntity
import com.example.myapplication.data.OportunidadEntity
import com.example.myapplication.data.OportunidadResumen
import com.example.myapplication.data.PropuestaEntity
import com.example.myapplication.data.Prioridad
import com.example.myapplication.data.Repositorio
import com.example.myapplication.data.ResultadoEntity
import com.example.myapplication.data.SeguimientoEntity
import com.example.myapplication.domain.DatosCondiciones
import com.example.myapplication.domain.DatosOportunidad
import com.example.myapplication.domain.DatosPropuesta
import com.example.myapplication.domain.DatosResultado
import com.example.myapplication.domain.DatosSeguimiento
import com.example.myapplication.domain.Filtros
import com.example.myapplication.domain.FiltroOportunidades
import com.example.myapplication.domain.Fechas
import com.example.myapplication.domain.Validar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Búsqueda, filtros, detalle y gestión de oportunidades y sus seguimientos. */
class OportunidadViewModel(private val repo: Repositorio) : ViewModel() {

    // ---------- Lista y filtros ----------

    private val filtro = MutableStateFlow(FiltroOportunidades())
    val filtroActual: StateFlow<FiltroOportunidades> = filtro.asStateFlow()

    val lista: StateFlow<List<OportunidadResumen>> =
        combine(repo.observarResumenOportunidades(), filtro) { datos, f -> Filtros.aplicar(datos, f) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun cambiarFiltro(cambio: (FiltroOportunidades) -> FiltroOportunidades) {
        filtro.update(cambio)
    }

    // ---------- Detalle (se consulta por id seleccionado) ----------

    private val idSeleccionada = MutableStateFlow(-1L)

    fun seleccionar(id: Long) {
        idSeleccionada.value = id
    }

    val oportunidad: StateFlow<OportunidadEntity?> = idSeleccionada
        .flatMapLatest { repo.observarOportunidad(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val seguimientos: StateFlow<List<SeguimientoEntity>> = idSeleccionada
        .flatMapLatest { repo.observarSeguimientos(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val propuestas: StateFlow<List<PropuestaEntity>> = idSeleccionada
        .flatMapLatest { repo.observarPropuestas(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val historial: StateFlow<List<HistorialEntity>> = idSeleccionada
        .flatMapLatest { repo.observarHistorial(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val resultado: StateFlow<ResultadoEntity?> = idSeleccionada
        .flatMapLatest { repo.observarResultado(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val evidencias: StateFlow<List<EvidenciaEntity>> = idSeleccionada
        .flatMapLatest { repo.observarEvidencias(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    suspend fun obtener(id: Long): OportunidadEntity? = repo.obtenerOportunidad(id)

    // ---------- Escritura ----------

    /** Valida y guarda. Devuelve los errores de validación; si está vacío, el guardado se hace en segundo plano. */
    fun guardarOportunidad(id: Long?, datos: DatosOportunidad, onOk: (Long) -> Unit): Map<String, String> {
        val errores = Validar.oportunidad(datos)
        if (errores.isNotEmpty()) return errores

        viewModelScope.launch {
            val usuarioId = repo.usuarioSesionId()
            val existente = if (id != null) repo.obtenerOportunidad(id) else null
            val evento = datos.eventoId?.let { repo.obtenerEvento(it) }
            val entidad = OportunidadEntity(
                id = existente?.id ?: 0L,
                nombre = datos.nombre.trim(),
                tipo = datos.tipo,
                descripcion = datos.descripcion.trim(),
                fuenteInformacion = datos.fuente.trim(),
                fechaDeteccion = datos.fechaDeteccion,
                responsableId = datos.responsableId,
                prioridad = datos.prioridad,
                potencialComercial = datos.potencial.toInt(),
                afinidadPublico = datos.afinidad.toInt(),
                estado = datos.estado,
                eventoId = datos.eventoId,
                // La organización se toma del evento: un evento pertenece a una organización.
                organizacionId = evento?.organizacionId ?: existente?.organizacionId,
                contactoId = datos.contactoId,
                fechaUltimaActualizacion = Fechas.ahora(),
                observaciones = datos.observaciones.trim(),
                creadoPorId = existente?.creadoPorId ?: usuarioId
            )
            if (existente == null) {
                // Solo se navega al detalle si el servidor realmente creó la oportunidad.
                repo.crearOportunidad(entidad, usuarioId)?.let(onOk)
            } else if (repo.editarOportunidad(entidad, usuarioId)) {
                onOk(existente.id)
            }
        }
        return emptyMap()
    }

    fun cambiarEstado(id: Long, estado: EstadoOportunidad) {
        viewModelScope.launch { repo.cambiarEstado(id, estado, repo.usuarioSesionId()) }
    }

    fun cambiarPrioridad(id: Long, prioridad: Prioridad) {
        viewModelScope.launch { repo.cambiarPrioridad(id, prioridad, repo.usuarioSesionId()) }
    }

    fun asignarResponsable(id: Long, responsableId: Long?) {
        viewModelScope.launch { repo.asignarResponsable(id, responsableId, repo.usuarioSesionId()) }
    }

    fun registrarSeguimiento(datos: DatosSeguimiento): Map<String, String> {
        val errores = Validar.seguimiento(datos)
        if (errores.isNotEmpty()) return errores
        viewModelScope.launch {
            repo.registrarSeguimiento(
                SeguimientoEntity(
                    oportunidadId = datos.oportunidadId,
                    tipoAccion = datos.tipo,
                    fecha = datos.fecha,
                    hora = datos.hora,
                    resultado = datos.resultado.trim(),
                    proximaAccion = datos.proximaAccion.trim(),
                    fechaProximoSeguimiento = datos.fechaProximoSeguimiento.trim().takeIf { it.isNotEmpty() },
                    observaciones = datos.observaciones.trim(),
                    usuarioId = null
                ),
                repo.usuarioSesionId()
            )
        }
        return emptyMap()
    }

    fun registrarPropuesta(datos: DatosPropuesta): Map<String, String> {
        val errores = Validar.propuesta(datos)
        if (errores.isNotEmpty()) return errores
        viewModelScope.launch {
            repo.registrarPropuesta(
                PropuestaEntity(
                    oportunidadId = datos.oportunidadId,
                    fechaEnvio = datos.fechaEnvio,
                    descripcion = datos.descripcion.trim(),
                    condicionesParticipacion = datos.condiciones.trim(),
                    costoReferencial = datos.costo.toLong(),
                    respondida = false
                ),
                repo.usuarioSesionId()
            )
        }
        return emptyMap()
    }

    fun responderPropuesta(propuesta: PropuestaEntity, respuesta: String): Map<String, String> {
        if (respuesta.isBlank()) return mapOf("respuesta" to "Campo obligatorio")
        viewModelScope.launch {
            repo.registrarRespuestaPropuesta(propuesta, respuesta.trim(), repo.usuarioSesionId())
        }
        return emptyMap()
    }

    fun guardarResultado(datos: DatosResultado): Map<String, String> {
        val errores = Validar.resultado(datos)
        if (errores.isNotEmpty()) return errores
        viewModelScope.launch {
            val usuarioId = repo.usuarioSesionId()
            val guardado = repo.guardarResultado(
                ResultadoEntity(
                    oportunidadId = datos.oportunidadId,
                    fechaRealizacion = datos.fechaRealizacion,
                    estadoFinal = datos.estadoFinal.trim(),
                    cantidadAsistentes = datos.asistentes.toInt(),
                    contactosGenerados = datos.contactos.toInt(),
                    personasInteresadas = datos.interesadas.toInt(),
                    inscripciones = datos.inscripciones.toInt(),
                    observaciones = datos.observaciones.trim(),
                    evaluacion = datos.evaluacion.trim(),
                    aprendizajes = datos.aprendizajes.trim()
                ),
                usuarioId
            )
            // Cerrar la oportunidad solo si el resultado quedó guardado en el servidor
            if (guardado && datos.cerrar) {
                repo.cambiarEstado(datos.oportunidadId, EstadoOportunidad.ACTIVACION_REALIZADA, usuarioId)
            }
        }
        return emptyMap()
    }

    // ---------- Módulo de gestión de activaciones ----------

    fun confirmarParticipacion(id: Long) {
        cambiarEstado(id, EstadoOportunidad.PARTICIPACION_CONFIRMADA)
    }

    /** Registra las condiciones (fecha, espacio, costo, requisitos) en el evento de la oportunidad. */
    fun guardarCondiciones(datos: DatosCondiciones): Map<String, String> {
        val errores = Validar.condiciones(datos)
        if (errores.isNotEmpty()) return errores
        viewModelScope.launch {
            val evento = repo.obtenerEvento(datos.eventoId) ?: return@launch
            repo.guardarEvento(
                evento.copy(
                    fechaInicio = datos.fechaInicio,
                    fechaTermino = datos.fechaTermino,
                    espaciosDisponibles = datos.espacios.toInt(),
                    costoReferencial = datos.costo.toLong(),
                    requisitos = datos.requisitos.trim(),
                    condicionesParticipacion = datos.condiciones.trim()
                )
            )
        }
        return emptyMap()
    }

    /** Adjunta una foto o documento ya leído del dispositivo. */
    fun adjuntarEvidencia(oportunidadId: Long, nombre: String, tipoContenido: String, contenido: ByteArray) {
        viewModelScope.launch {
            repo.adjuntarEvidencia(oportunidadId, nombre, tipoContenido, contenido, repo.usuarioSesionId())
        }
    }

    fun eliminarEvidencia(id: Long) {
        viewModelScope.launch { repo.eliminarEvidencia(id, repo.usuarioSesionId()) }
    }

    /** Elimina la oportunidad y, si el servidor lo confirma, ejecuta onEliminada (p. ej. volver a la lista). */
    fun eliminarOportunidad(id: Long, onEliminada: () -> Unit) {
        viewModelScope.launch {
            if (repo.eliminarOportunidad(id)) onEliminada()
        }
    }
}
