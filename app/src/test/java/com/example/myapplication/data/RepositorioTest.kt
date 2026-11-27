package com.example.myapplication.data

import com.example.myapplication.contacto
import com.example.myapplication.data.remote.ErroresRed
import com.example.myapplication.data.remote.EventosApi
import io.mockk.slot
import okhttp3.MultipartBody
import com.example.myapplication.data.remote.OportunidadesApi
import com.example.myapplication.data.remote.RespuestaRequest
import com.example.myapplication.data.remote.UsuarioDto
import com.example.myapplication.data.remote.UsuariosApi
import com.example.myapplication.data.remote.errorHttp
import com.example.myapplication.domain.Fechas
import com.example.myapplication.evento
import com.example.myapplication.oportunidad
import com.example.myapplication.organizacion
import com.example.myapplication.propuesta
import com.example.myapplication.seguimiento
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import java.io.IOException

/** Simula los tres microservicios y la base local para probar el Repositorio sin red ni Android. */
private class Entorno(sesionInicial: Long = -1L) {
    val dao = mockk<AppDao>(relaxed = true)
    val usuarios = mockk<UsuariosApi>()
    val eventos = mockk<EventosApi>()
    val oportunidades = mockk<OportunidadesApi>()
    val sesion = mockk<SesionStore>(relaxed = true)

    val dto = UsuarioDto(5, "Ana", "ana@ejemplo.com", Perfil.COMERCIAL, "Ventas", "RM", true, "f", "f")

    init {
        every { sesion.leer() } returns sesionInicial
        servidorDisponible()
    }

    val repo = Repositorio(dao, usuarios, eventos, oportunidades, sesion)

    /** Todas las lecturas del servidor responden bien (lo necesita sincronizar() tras cada escritura). */
    fun servidorDisponible() {
        coEvery { usuarios.listar() } returns listOf(dto)
        coEvery { eventos.organizaciones() } returns listOf(organizacion())
        coEvery { eventos.eventos() } returns listOf(evento())
        coEvery { eventos.contactos() } returns listOf(contacto())
        coEvery { oportunidades.oportunidades() } returns listOf(oportunidad())
        coEvery { oportunidades.seguimientos() } returns emptyList()
        coEvery { oportunidades.propuestas() } returns emptyList()
        coEvery { oportunidades.historial() } returns emptyList()
        coEvery { oportunidades.resultados() } returns emptyList()
        coEvery { oportunidades.evidencias() } returns emptyList()
    }

    fun sincronizaciones() = coVerify(exactly = 1) {
        dao.reemplazarGestion(any(), any(), any(), any(), any(), any())
    }

    fun sinSincronizar() = coVerify(exactly = 0) {
        dao.reemplazarGestion(any(), any(), any(), any(), any(), any())
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class RepositorioTest : StringSpec({

    // ---------- Sincronización ----------

    "sincronizar descarga todo, reemplaza la caché y marca conectado" {
        runTest {
            val e = Entorno()
            e.repo.sincronizar() shouldBe true
            e.repo.conectado.value shouldBe true
            e.repo.serviciosSinConexion.value shouldBe emptyList()
            coVerify(exactly = 1) {
                e.dao.reemplazarUsuarios(match { it.single().claveHash == "" && it.single().correo == "ana@ejemplo.com" })
            }
            coVerify(exactly = 1) { e.dao.reemplazarCatalogo(match { it.size == 1 }, match { it.size == 1 }, match { it.size == 1 }) }
            e.sincronizaciones()
        }
    }

    "si un servicio no responde, los otros se actualizan igual y se informa cuál falló" {
        runTest {
            val e = Entorno()
            coEvery { e.eventos.eventos() } throws IOException("sin red")

            e.repo.sincronizar() shouldBe false

            e.repo.conectado.value shouldBe false
            e.repo.serviciosSinConexion.value.single().startsWith("eventos-service") shouldBe true
            coVerify(exactly = 1) { e.dao.reemplazarUsuarios(any()) }
            coVerify(exactly = 0) { e.dao.reemplazarCatalogo(any(), any(), any()) }
            e.sincronizaciones() // oportunidades-service sí respondió
        }
    }

    "si ningún servicio responde se conserva toda la caché" {
        runTest {
            val e = Entorno()
            coEvery { e.usuarios.listar() } throws IOException()
            coEvery { e.eventos.organizaciones() } throws IOException()
            coEvery { e.oportunidades.oportunidades() } throws IOException()

            e.repo.sincronizar() shouldBe false

            e.repo.serviciosSinConexion.value.size shouldBe 3
            coVerify(exactly = 0) { e.dao.reemplazarUsuarios(any()) }
            coVerify(exactly = 0) { e.dao.reemplazarCatalogo(any(), any(), any()) }
            e.sinSincronizar()
        }
    }

    "al volver la conexión sincronizar marca conectado otra vez" {
        runTest {
            val e = Entorno()
            coEvery { e.usuarios.listar() } throws IOException()
            e.repo.sincronizar() shouldBe false
            e.servidorDisponible()
            e.repo.sincronizar() shouldBe true
            e.repo.conectado.value shouldBe true
        }
    }

    // ---------- Sesión ----------

    "iniciarSesion correcta guarda la sesión y sincroniza" {
        runTest {
            val e = Entorno()
            coEvery { e.usuarios.login(any()) } returns e.dto

            e.repo.iniciarSesion(" ana@ejemplo.com ", "123456") shouldBe ResultadoAuth.Ok

            e.repo.sesionIniciada() shouldBe true
            e.repo.usuarioSesionId() shouldBe 5L
            verify { e.sesion.guardar(5L) }
            coVerify { e.dao.cargarUsuarios(match { it.single().id == 5L }) }
            coVerify { e.usuarios.login(match { it.correo == "ana@ejemplo.com" && it.clave == "123456" }) }
            e.sincronizaciones()
        }
    }

    "iniciarSesion con HTTP 401 informa credenciales inválidas" {
        runTest {
            val e = Entorno()
            coEvery { e.usuarios.login(any()) } throws errorHttp(401)
            e.repo.iniciarSesion("a@b.cl", "x") shouldBe ResultadoAuth.CredencialesInvalidas
            e.repo.sesionIniciada() shouldBe false
        }
    }

    "iniciarSesion sin conexión informa el error de red" {
        runTest {
            val e = Entorno()
            coEvery { e.usuarios.login(any()) } throws IOException()
            e.repo.iniciarSesion("a@b.cl", "x") shouldBe ResultadoAuth.ErrorRed(ErroresRed.SIN_CONEXION)
        }
    }

    "sin conexión se puede entrar con un usuario de demostración" {
        runTest {
            val e = Entorno()
            coEvery { e.usuarios.login(any()) } throws IOException()
            e.repo.iniciarSesion("COMERCIAL@ejemplo.com ", "123456") shouldBe ResultadoAuth.Ok
            e.repo.usuarioSesionId() shouldBe 1L
            verify { e.sesion.guardar(1L) }
        }
    }

    "sin conexión una clave incorrecta de un usuario de demostración no entra" {
        runTest {
            val e = Entorno()
            coEvery { e.usuarios.login(any()) } throws IOException()
            e.repo.iniciarSesion("comercial@ejemplo.com", "mala") shouldBe ResultadoAuth.ErrorRed(ErroresRed.SIN_CONEXION)
            e.repo.sesionIniciada() shouldBe false
        }
    }

    "sembrarSiVacio carga los usuarios de demostración solo si la caché está vacía" {
        runTest {
            val e = Entorno()
            coEvery { e.dao.contarUsuarios() } returns 0
            e.repo.sembrarSiVacio()
            coVerify(exactly = 1) { e.dao.cargarUsuarios(match { it.size == 3 && it.all { u -> u.claveHash.isNotEmpty() } }) }
            coVerify(exactly = 1) { e.dao.cargarOrganizaciones(match { it.size == 4 && it.map { o -> o.id } == listOf(1L, 2L, 3L, 4L) }) }
            coVerify(exactly = 1) { e.dao.cargarEventos(match { it.size == 5 }) }
            coVerify(exactly = 1) { e.dao.cargarContactos(match { it.size == 4 }) }
            coVerify(exactly = 1) { e.dao.cargarOportunidades(match { it.size == 6 && it.all { o -> o.eventoId != null } }) }
            coVerify(exactly = 1) { e.dao.cargarSeguimientos(match { it.size == 6 }) }
            coVerify(exactly = 1) { e.dao.cargarPropuestas(match { it.size == 3 }) }
            coVerify(exactly = 1) { e.dao.cargarHistorial(match { it.size == 6 }) }

            coEvery { e.dao.contarUsuarios() } returns 3
            coEvery { e.dao.contarOportunidades() } returns 6
            e.repo.sembrarSiVacio()
            coVerify(exactly = 1) { e.dao.cargarUsuarios(any()) }

            // Hay usuarios (por ejemplo de una versión anterior) pero ninguna oportunidad: se siembra de nuevo
            coEvery { e.dao.contarOportunidades() } returns 0
            e.repo.sembrarSiVacio()
            coVerify(exactly = 2) { e.dao.cargarUsuarios(any()) }
        }
    }

    "registrarUsuario correcto abre la sesión" {
        runTest {
            val e = Entorno()
            coEvery { e.usuarios.registro(any()) } returns e.dto
            e.repo.registrarUsuario(" Ana ", "ana@ejemplo.com", "123456", " Ventas ", " RM ") shouldBe ResultadoAuth.Ok
            coVerify { e.usuarios.registro(match { it.nombre == "Ana" && it.area == "Ventas" && it.zona == "RM" }) }
            e.repo.usuarioSesionId() shouldBe 5L
        }
    }

    "registrarUsuario con HTTP 409 informa correo duplicado" {
        runTest {
            val e = Entorno()
            coEvery { e.usuarios.registro(any()) } throws errorHttp(409)
            e.repo.registrarUsuario("A", "a@b.cl", "123456", "V", "R") shouldBe ResultadoAuth.CorreoDuplicado
        }
    }

    "registrarUsuario con otro error informa el mensaje del servidor" {
        runTest {
            val e = Entorno()
            coEvery { e.usuarios.registro(any()) } throws errorHttp(400, """{"mensaje":"Datos inválidos"}""")
            e.repo.registrarUsuario("A", "a@b.cl", "123456", "V", "R") shouldBe ResultadoAuth.ErrorRed("Datos inválidos")
        }
    }

    "cerrarSesion borra la sesión guardada" {
        runTest {
            val e = Entorno(sesionInicial = 5L)
            e.repo.sesionIniciada() shouldBe true
            e.repo.cerrarSesion()
            e.repo.sesionIniciada() shouldBe false
            e.repo.usuarioSesionId() shouldBe null
            verify { e.sesion.borrar() }
        }
    }

    "usuarioActual emite null sin sesión y el usuario de la caché con sesión" {
        runTest {
            Entorno().repo.usuarioActual().first() shouldBe null

            val e = Entorno(sesionInicial = 5L)
            val u = e.dto.aEntidad()
            every { e.dao.observarUsuario(5L) } returns flowOf(u)
            e.repo.usuarioActual().first() shouldBe u
        }
    }

    // ---------- Catálogos ----------

    "guardarEvento con id 0 crea y con id existente actualiza, y luego sincroniza" {
        runTest {
            val e = Entorno()
            coEvery { e.eventos.crearEvento(any()) } returns evento(id = 9)
            coEvery { e.eventos.actualizarEvento(any(), any()) } returns evento(id = 3)

            e.repo.guardarEvento(evento(id = 0)) shouldBe true
            e.repo.guardarEvento(evento(id = 3)) shouldBe true

            coVerify(exactly = 1) { e.eventos.crearEvento(any()) }
            coVerify(exactly = 1) { e.eventos.actualizarEvento(3L, any()) }
        }
    }

    "guardarOrganizacion y guardarContacto distinguen crear de editar" {
        runTest {
            val e = Entorno()
            coEvery { e.eventos.crearOrganizacion(any()) } returns organizacion()
            coEvery { e.eventos.actualizarOrganizacion(any(), any()) } returns organizacion()
            coEvery { e.eventos.crearContacto(any()) } returns contacto()
            coEvery { e.eventos.actualizarContacto(any(), any()) } returns contacto()

            e.repo.guardarOrganizacion(organizacion(id = 0)) shouldBe true
            e.repo.guardarOrganizacion(organizacion(id = 2)) shouldBe true
            e.repo.guardarContacto(contacto(id = 0)) shouldBe true
            e.repo.guardarContacto(contacto(id = 4)) shouldBe true

            coVerify(exactly = 1) { e.eventos.crearOrganizacion(any()) }
            coVerify(exactly = 1) { e.eventos.actualizarOrganizacion(2L, any()) }
            coVerify(exactly = 1) { e.eventos.crearContacto(any()) }
            coVerify(exactly = 1) { e.eventos.actualizarContacto(4L, any()) }
        }
    }

    "si el servidor rechaza el guardado se publica el mensaje y no se sincroniza" {
        runTest {
            val e = Entorno()
            val recibidos = mutableListOf<String>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { e.repo.mensajes.toList(recibidos) }
            coEvery { e.eventos.crearEvento(any()) } throws errorHttp(400, """{"mensaje":"Datos inválidos"}""")

            e.repo.guardarEvento(evento(id = 0)) shouldBe false

            recibidos shouldBe listOf("Datos inválidos")
            e.sinSincronizar()
        }
    }

    "sin conexión el guardado falla con el mensaje de falta de conexión" {
        runTest {
            val e = Entorno()
            val recibidos = mutableListOf<String>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { e.repo.mensajes.toList(recibidos) }
            coEvery { e.eventos.actualizarContacto(any(), any()) } throws IOException()

            e.repo.guardarContacto(contacto(id = 4)) shouldBe false
            recibidos shouldBe listOf(ErroresRed.SIN_CONEXION)
        }
    }

    // ---------- Eliminación ----------

    "eliminar correctamente devuelve Realizada y sincroniza" {
        runTest {
            val e = Entorno()
            coEvery { e.eventos.eliminarEvento(1) } returns Unit
            coEvery { e.eventos.eliminarOrganizacion(2) } returns Unit
            coEvery { e.eventos.eliminarContacto(3) } returns Unit

            e.repo.eliminarEvento(1) shouldBe Eliminacion.Realizada
            e.repo.eliminarOrganizacion(2) shouldBe Eliminacion.Realizada
            e.repo.eliminarContacto(3) shouldBe Eliminacion.Realizada

            coVerify(exactly = 3) { e.dao.reemplazarGestion(any(), any(), any(), any(), any(), any()) }
        }
    }

    "eliminar algo con dependencias (HTTP 409) queda bloqueado con el motivo del servidor" {
        runTest {
            val e = Entorno()
            val motivo = "No se puede eliminar: tiene oportunidades asociadas"
            coEvery { e.eventos.eliminarEvento(1) } throws errorHttp(409, """{"mensaje":"$motivo"}""")

            e.repo.eliminarEvento(1) shouldBe Eliminacion.Bloqueada(motivo)
            e.sinSincronizar()
        }
    }

    "eliminar sin conexión queda bloqueado con el mensaje de red" {
        runTest {
            val e = Entorno()
            coEvery { e.eventos.eliminarContacto(3) } throws IOException()
            e.repo.eliminarContacto(3) shouldBe Eliminacion.Bloqueada(ErroresRed.SIN_CONEXION)
        }
    }

    // ---------- Oportunidades ----------

    "crearOportunidad devuelve el id asignado por el servidor" {
        runTest {
            val e = Entorno()
            coEvery { e.oportunidades.crear(any(), 5L) } returns oportunidad(id = 42)
            e.repo.crearOportunidad(oportunidad(id = 0), 5L) shouldBe 42L
        }
    }

    "crearOportunidad devuelve null si el servidor falla" {
        runTest {
            val e = Entorno()
            coEvery { e.oportunidades.crear(any(), any()) } throws IOException()
            e.repo.crearOportunidad(oportunidad(id = 0), 5L) shouldBe null
        }
    }

    "editarOportunidad devuelve true o false según el resultado" {
        runTest {
            val e = Entorno()
            coEvery { e.oportunidades.actualizar(7, any(), 5L) } returns oportunidad(id = 7)
            e.repo.editarOportunidad(oportunidad(id = 7), 5L) shouldBe true

            coEvery { e.oportunidades.actualizar(8, any(), 5L) } throws errorHttp(404)
            e.repo.editarOportunidad(oportunidad(id = 8), 5L) shouldBe false
        }
    }

    "cambiar estado, prioridad y responsable llaman al servicio con el usuario que actúa" {
        runTest {
            val e = Entorno()
            coEvery { e.oportunidades.cambiarEstado(any(), any(), any()) } returns oportunidad()
            coEvery { e.oportunidades.cambiarPrioridad(any(), any(), any()) } returns oportunidad()
            coEvery { e.oportunidades.asignarResponsable(any(), any(), any()) } returns oportunidad()

            e.repo.cambiarEstado(1, EstadoOportunidad.CONTACTO_REALIZADO, 5L)
            e.repo.cambiarPrioridad(1, Prioridad.ALTA, 5L)
            e.repo.asignarResponsable(1, null, 5L)

            coVerify { e.oportunidades.cambiarEstado(1, EstadoOportunidad.CONTACTO_REALIZADO, 5L) }
            coVerify { e.oportunidades.cambiarPrioridad(1, Prioridad.ALTA, 5L) }
            coVerify { e.oportunidades.asignarResponsable(1, null, 5L) }
        }
    }

    "un fallo al cambiar el estado se informa sin lanzar excepción" {
        runTest {
            val e = Entorno()
            val recibidos = mutableListOf<String>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { e.repo.mensajes.toList(recibidos) }
            coEvery { e.oportunidades.cambiarEstado(any(), any(), any()) } throws IOException()

            e.repo.cambiarEstado(1, EstadoOportunidad.DESCARTADA, 5L)

            recibidos shouldBe listOf(ErroresRed.SIN_CONEXION)
        }
    }

    "registrar seguimiento, propuesta y resultado devuelven true al guardarse" {
        runTest {
            val e = Entorno()
            val res = ResultadoEntity(1, "2026-11-20", "Realizada", 10, 2, 3, 1, "", "", "")
            coEvery { e.oportunidades.registrarSeguimiento(1, any(), 5L) } returns seguimiento()
            coEvery { e.oportunidades.registrarPropuesta(1, any(), 5L) } returns propuesta()
            coEvery { e.oportunidades.guardarResultado(1, any(), 5L) } returns res

            e.repo.registrarSeguimiento(seguimiento(oportunidadId = 1), 5L) shouldBe true
            e.repo.registrarPropuesta(propuesta(oportunidadId = 1), 5L) shouldBe true
            e.repo.guardarResultado(res, 5L) shouldBe true
        }
    }

    "registrar seguimiento, propuesta y resultado devuelven false si el servidor falla" {
        runTest {
            val e = Entorno()
            val res = ResultadoEntity(1, "2026-11-20", "Realizada", 10, 2, 3, 1, "", "", "")
            coEvery { e.oportunidades.registrarSeguimiento(any(), any(), any()) } throws IOException()
            coEvery { e.oportunidades.registrarPropuesta(any(), any(), any()) } throws IOException()
            coEvery { e.oportunidades.guardarResultado(any(), any(), any()) } throws IOException()

            e.repo.registrarSeguimiento(seguimiento(), 5L) shouldBe false
            e.repo.registrarPropuesta(propuesta(), 5L) shouldBe false
            e.repo.guardarResultado(res, 5L) shouldBe false
        }
    }

    "registrarRespuestaPropuesta envía el texto de la respuesta" {
        runTest {
            val e = Entorno()
            coEvery { e.oportunidades.responderPropuesta(any(), any(), any()) } returns propuesta(respondida = true)
            e.repo.registrarRespuestaPropuesta(propuesta(id = 4), "Aceptada", 5L)
            coVerify { e.oportunidades.responderPropuesta(4, RespuestaRequest("Aceptada"), 5L) }
        }
    }

    "eliminarOportunidad devuelve true si se eliminó y false si falló" {
        runTest {
            val e = Entorno()
            coEvery { e.oportunidades.eliminar(1) } returns Unit
            coEvery { e.oportunidades.eliminar(2) } throws errorHttp(404)
            e.repo.eliminarOportunidad(1) shouldBe true
            e.repo.eliminarOportunidad(2) shouldBe false
        }
    }

    // ---------- Evidencias ----------

    "adjuntarEvidencia sube el archivo como multipart con su nombre" {
        runTest {
            val e = Entorno()
            val parte = slot<MultipartBody.Part>()
            coEvery { e.oportunidades.subirEvidencia(1, capture(parte), 5L) } returns
                EvidenciaEntity(1, 1, "stand.png", "image/png", 4, "2026-11-23 10:00", 5L)

            e.repo.adjuntarEvidencia(1, "stand.png", "image/png", byteArrayOf(1, 2, 3, 4), 5L) shouldBe true

            parte.captured.body.contentLength() shouldBe 4L
            parte.captured.headers?.get("Content-Disposition")?.contains("stand.png") shouldBe true
        }
    }

    "adjuntarEvidencia informa el error del servidor y devuelve false" {
        runTest {
            val e = Entorno()
            val recibidos = mutableListOf<String>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { e.repo.mensajes.toList(recibidos) }
            coEvery { e.oportunidades.subirEvidencia(any(), any(), any()) } throws
                errorHttp(400, """{"mensaje":"El archivo supera el máximo de 10 MB"}""")

            e.repo.adjuntarEvidencia(1, "grande.pdf", "application/pdf", byteArrayOf(1), 5L) shouldBe false
            recibidos shouldBe listOf("El archivo supera el máximo de 10 MB")
        }
    }

    "eliminarEvidencia y observarEvidencias" {
        runTest {
            val e = Entorno()
            coEvery { e.oportunidades.eliminarEvidencia(3, 5L) } returns Unit
            e.repo.eliminarEvidencia(3, 5L) shouldBe true

            coEvery { e.oportunidades.eliminarEvidencia(4, 5L) } throws IOException()
            e.repo.eliminarEvidencia(4, 5L) shouldBe false

            val ev = EvidenciaEntity(1, 1, "a.pdf", "application/pdf", 10, "f", null)
            every { e.dao.observarEvidencias(1) } returns flowOf(listOf(ev))
            e.repo.observarEvidencias(1).first() shouldBe listOf(ev)
        }
    }

    // ---------- Lecturas desde la caché ----------

    "las lecturas se delegan en la base local" {
        runTest {
            val e = Entorno()
            val ev = evento()
            every { e.dao.observarEventos() } returns flowOf(listOf(ev))
            every { e.dao.observarOrganizaciones() } returns flowOf(listOf(organizacion()))
            every { e.dao.observarContactos() } returns flowOf(listOf(contacto()))
            every { e.dao.observarUsuarios() } returns flowOf(listOf(e.dto.aEntidad()))
            every { e.dao.observarOportunidad(1) } returns flowOf(oportunidad())
            every { e.dao.observarSeguimientos(1) } returns flowOf(listOf(seguimiento()))
            every { e.dao.observarPropuestas(1) } returns flowOf(listOf(propuesta()))
            every { e.dao.observarHistorial(1) } returns flowOf(emptyList())
            every { e.dao.observarResultado(1) } returns flowOf(null)
            every { e.dao.observarResumen() } returns flowOf(emptyList())
            every { e.dao.observarTodasOportunidades() } returns flowOf(listOf(oportunidad()))
            coEvery { e.dao.obtenerEvento(1) } returns ev
            coEvery { e.dao.obtenerOportunidad(1) } returns oportunidad()

            e.repo.observarEventos().first() shouldBe listOf(ev)
            e.repo.observarOrganizaciones().first().size shouldBe 1
            e.repo.observarContactos().first().size shouldBe 1
            e.repo.observarUsuarios().first().size shouldBe 1
            e.repo.observarOportunidad(1).first() shouldBe oportunidad()
            e.repo.observarSeguimientos(1).first().size shouldBe 1
            e.repo.observarPropuestas(1).first().size shouldBe 1
            e.repo.observarHistorial(1).first() shouldBe emptyList()
            e.repo.observarResultado(1).first() shouldBe null
            e.repo.observarResumenOportunidades().first() shouldBe emptyList()
            e.repo.observarOportunidadesEntidades().first().size shouldBe 1
            e.repo.obtenerEvento(1) shouldBe ev
            e.repo.obtenerOportunidad(1) shouldBe oportunidad()
        }
    }

    "observarAlertas combina los datos locales con las reglas de negocio" {
        runTest {
            val e = Entorno()
            every { e.dao.observarTodasOportunidades() } returns flowOf(emptyList())
            every { e.dao.observarEventos() } returns flowOf(listOf(evento(fechaInicio = Fechas.hoy())))
            every { e.dao.observarTodosSeguimientos() } returns flowOf(emptyList())
            every { e.dao.observarTodasPropuestas() } returns flowOf(listOf(propuesta()))

            val tipos = e.repo.observarAlertas().first().map { it.tipo.name }.sorted()
            tipos shouldBe listOf("EVENTO_PROXIMO", "PROPUESTA_SIN_RESPUESTA")
        }
    }
})
