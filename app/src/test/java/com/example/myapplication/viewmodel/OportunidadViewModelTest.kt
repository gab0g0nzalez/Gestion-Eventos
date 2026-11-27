package com.example.myapplication.viewmodel

import com.example.myapplication.data.EstadoOportunidad
import com.example.myapplication.data.OportunidadEntity
import com.example.myapplication.data.Prioridad
import com.example.myapplication.data.PropuestaEntity
import com.example.myapplication.data.Repositorio
import com.example.myapplication.data.ResultadoEntity
import com.example.myapplication.data.SeguimientoEntity
import com.example.myapplication.domain.DatosCondiciones
import com.example.myapplication.domain.DatosOportunidad
import com.example.myapplication.domain.DatosPropuesta
import com.example.myapplication.domain.DatosResultado
import com.example.myapplication.domain.DatosSeguimiento
import com.example.myapplication.evento
import com.example.myapplication.oportunidad
import com.example.myapplication.propuesta
import com.example.myapplication.resumen
import com.example.myapplication.seguimiento
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class OportunidadViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    fun repoBase(): Repositorio {
        val repo = mockk<Repositorio>()
        every { repo.observarResumenOportunidades() } returns flowOf(
            listOf(
                resumen(1, "Feria dental", EstadoOportunidad.CONTACTO_REALIZADO, Prioridad.ALTA),
                resumen(2, "Jornada municipal", EstadoOportunidad.PROPUESTA_ENVIADA, Prioridad.BAJA)
            )
        )
        every { repo.observarOportunidad(any()) } returns flowOf(oportunidad(1))
        every { repo.observarSeguimientos(any()) } returns flowOf(listOf(seguimiento()))
        every { repo.observarPropuestas(any()) } returns flowOf(listOf(propuesta()))
        every { repo.observarHistorial(any()) } returns flowOf(emptyList())
        every { repo.observarResultado(any()) } returns flowOf(null)
        every { repo.observarEvidencias(any()) } returns flowOf(emptyList())
        every { repo.usuarioSesionId() } returns 5L
        return repo
    }

    val datosValidos = DatosOportunidad(nombre = "  Stand  ", eventoId = 1L, potencial = "4", afinidad = "2")

    // ---------- Lista y filtros ----------

    "la lista se filtra según el filtro actual" {
        runTest {
            val vm = OportunidadViewModel(repoBase())
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.lista.collect {} }

            vm.lista.value.size shouldBe 2
            vm.cambiarFiltro { it.copy(prioridad = Prioridad.ALTA) }
            vm.lista.value.map { it.id } shouldBe listOf(1L)
            vm.filtroActual.value.prioridad shouldBe Prioridad.ALTA
            vm.cambiarFiltro { it.copy(prioridad = null, texto = "municipal") }
            vm.lista.value.map { it.id } shouldBe listOf(2L)
        }
    }

    // ---------- Detalle ----------

    "seleccionar carga el detalle de la oportunidad" {
        runTest {
            val repo = repoBase()
            val vm = OportunidadViewModel(repo)
            val d = UnconfinedTestDispatcher(testScheduler)
            backgroundScope.launch(d) { vm.oportunidad.collect {} }
            backgroundScope.launch(d) { vm.seguimientos.collect {} }
            backgroundScope.launch(d) { vm.propuestas.collect {} }
            backgroundScope.launch(d) { vm.historial.collect {} }
            backgroundScope.launch(d) { vm.resultado.collect {} }

            vm.seleccionar(1L)

            vm.oportunidad.value shouldBe oportunidad(1)
            vm.seguimientos.value.size shouldBe 1
            vm.propuestas.value.size shouldBe 1
            vm.historial.value shouldBe emptyList()
            vm.resultado.value shouldBe null
        }
    }

    "obtener consulta una oportunidad puntual" {
        runTest {
            val repo = repoBase()
            coEvery { repo.obtenerOportunidad(1) } returns oportunidad(1)
            OportunidadViewModel(repo).obtener(1) shouldBe oportunidad(1)
        }
    }

    // ---------- Crear y editar ----------

    "guardarOportunidad inválida devuelve errores y no llama al servidor" {
        val repo = repoBase()
        val errores = OportunidadViewModel(repo).guardarOportunidad(null, DatosOportunidad()) { }
        errores.keys.containsAll(listOf("nombre", "evento")) shouldBe true
        coVerify(exactly = 0) { repo.crearOportunidad(any(), any()) }
    }

    "guardarOportunidad nueva toma la organización del evento y navega con el id del servidor" {
        val repo = repoBase()
        coEvery { repo.obtenerEvento(1L) } returns evento(organizacionId = 7L)
        val capturada = slot<OportunidadEntity>()
        coEvery { repo.crearOportunidad(capture(capturada), 5L) } returns 42L
        var idRecibido = -1L

        OportunidadViewModel(repo).guardarOportunidad(null, datosValidos) { idRecibido = it } shouldBe emptyMap()

        idRecibido shouldBe 42L
        capturada.captured.id shouldBe 0L
        capturada.captured.nombre shouldBe "Stand"
        capturada.captured.organizacionId shouldBe 7L
        capturada.captured.potencialComercial shouldBe 4
        capturada.captured.afinidadPublico shouldBe 2
        capturada.captured.creadoPorId shouldBe 5L
    }

    "si el servidor no crea la oportunidad no se navega" {
        val repo = repoBase()
        coEvery { repo.obtenerEvento(any()) } returns evento()
        coEvery { repo.crearOportunidad(any(), any()) } returns null
        var navego = false
        OportunidadViewModel(repo).guardarOportunidad(null, datosValidos) { navego = true }
        navego shouldBe false
    }

    "guardarOportunidad existente edita y conserva quién la creó" {
        val repo = repoBase()
        coEvery { repo.obtenerOportunidad(9L) } returns oportunidad(id = 9L, creadoPor = 3L)
        coEvery { repo.obtenerEvento(any()) } returns evento(organizacionId = null)
        val capturada = slot<OportunidadEntity>()
        coEvery { repo.editarOportunidad(capture(capturada), 5L) } returns true
        var idRecibido = -1L

        OportunidadViewModel(repo).guardarOportunidad(9L, datosValidos) { idRecibido = it }

        idRecibido shouldBe 9L
        capturada.captured.id shouldBe 9L
        capturada.captured.creadoPorId shouldBe 3L
        capturada.captured.organizacionId shouldBe 1L // se conserva la de la oportunidad existente
    }

    "si el servidor no confirma la edición no se navega" {
        val repo = repoBase()
        coEvery { repo.obtenerOportunidad(9L) } returns oportunidad(id = 9L)
        coEvery { repo.obtenerEvento(any()) } returns evento()
        coEvery { repo.editarOportunidad(any(), any()) } returns false
        var navego = false
        OportunidadViewModel(repo).guardarOportunidad(9L, datosValidos) { navego = true }
        navego shouldBe false
    }

    // ---------- Cambios de gestión ----------

    "cambiar estado, prioridad y responsable registran al usuario de la sesión" {
        val repo = repoBase()
        coEvery { repo.cambiarEstado(any(), any(), any()) } returns Unit
        coEvery { repo.cambiarPrioridad(any(), any(), any()) } returns Unit
        coEvery { repo.asignarResponsable(any(), any(), any()) } returns Unit
        val vm = OportunidadViewModel(repo)

        vm.cambiarEstado(1, EstadoOportunidad.DESCARTADA)
        vm.cambiarPrioridad(1, Prioridad.BAJA)
        vm.asignarResponsable(1, 8L)

        coVerify { repo.cambiarEstado(1, EstadoOportunidad.DESCARTADA, 5L) }
        coVerify { repo.cambiarPrioridad(1, Prioridad.BAJA, 5L) }
        coVerify { repo.asignarResponsable(1, 8L, 5L) }
    }

    // ---------- Seguimientos, propuestas, resultados ----------

    "registrarSeguimiento inválido devuelve errores" {
        val repo = repoBase()
        val errores = OportunidadViewModel(repo).registrarSeguimiento(DatosSeguimiento(1L, resultado = ""))
        errores.keys.contains("resultado") shouldBe true
        coVerify(exactly = 0) { repo.registrarSeguimiento(any(), any()) }
    }

    "registrarSeguimiento válido guarda con la fecha de próximo seguimiento opcional" {
        val repo = repoBase()
        val capturado = slot<SeguimientoEntity>()
        coEvery { repo.registrarSeguimiento(capture(capturado), 5L) } returns true
        val vm = OportunidadViewModel(repo)

        vm.registrarSeguimiento(DatosSeguimiento(1L, resultado = " Llamada ok ")) shouldBe emptyMap()
        capturado.captured.resultado shouldBe "Llamada ok"
        capturado.captured.fechaProximoSeguimiento shouldBe null

        vm.registrarSeguimiento(DatosSeguimiento(1L, fecha = "2026-11-10", resultado = "ok", fechaProximoSeguimiento = "2026-11-20"))
        capturado.captured.fechaProximoSeguimiento shouldBe "2026-11-20"
    }

    "registrarPropuesta valida y guarda" {
        val repo = repoBase()
        OportunidadViewModel(repo).registrarPropuesta(DatosPropuesta(1L, descripcion = "")).keys.contains("descripcion") shouldBe true

        val capturada = slot<PropuestaEntity>()
        coEvery { repo.registrarPropuesta(capture(capturada), 5L) } returns true
        OportunidadViewModel(repo).registrarPropuesta(DatosPropuesta(1L, descripcion = "Stand", costo = "1500")) shouldBe emptyMap()
        capturada.captured.costoReferencial shouldBe 1500L
        capturada.captured.respondida shouldBe false
    }

    "responderPropuesta exige texto y luego registra la respuesta" {
        val repo = repoBase()
        coEvery { repo.registrarRespuestaPropuesta(any(), any(), any()) } returns Unit
        val vm = OportunidadViewModel(repo)

        vm.responderPropuesta(propuesta(), "  ") shouldBe mapOf("respuesta" to "Campo obligatorio")
        vm.responderPropuesta(propuesta(id = 4), " Aceptada ") shouldBe emptyMap()

        coVerify(exactly = 1) { repo.registrarRespuestaPropuesta(any(), any(), any()) }
        coVerify { repo.registrarRespuestaPropuesta(match { it.id == 4L }, "Aceptada", 5L) }
    }

    "guardarResultado valida y convierte las cifras" {
        val repo = repoBase()
        val vm = OportunidadViewModel(repo)
        vm.guardarResultado(DatosResultado(1L, estadoFinal = "")).keys.contains("estadoFinal") shouldBe true

        val capturado = slot<ResultadoEntity>()
        coEvery { repo.guardarResultado(capture(capturado), 5L) } returns true
        vm.guardarResultado(DatosResultado(1L, estadoFinal = " Realizada ", asistentes = "50", contactos = "8")) shouldBe emptyMap()
        capturado.captured.estadoFinal shouldBe "Realizada"
        capturado.captured.cantidadAsistentes shouldBe 50
        capturado.captured.contactosGenerados shouldBe 8
    }

    // ---------- Eliminación ----------

    "eliminarOportunidad solo avisa a la pantalla si el servidor la eliminó" {
        val repo = repoBase()
        coEvery { repo.eliminarOportunidad(7L) } returns true
        coEvery { repo.eliminarOportunidad(8L) } returns false
        val vm = OportunidadViewModel(repo)
        var eliminadas = 0

        vm.eliminarOportunidad(7L) { eliminadas++ }
        vm.eliminarOportunidad(8L) { eliminadas++ }

        eliminadas shouldBe 1
        coVerify { repo.eliminarOportunidad(7L) }
    }

    // ---------- Módulo de gestión de activaciones ----------

    "guardarResultado con cierre pasa la oportunidad a activación realizada" {
        val repo = repoBase()
        coEvery { repo.guardarResultado(any(), 5L) } returns true
        coEvery { repo.cambiarEstado(any(), any(), any()) } returns Unit
        OportunidadViewModel(repo).guardarResultado(DatosResultado(3L, estadoFinal = "Realizada", cerrar = true)) shouldBe emptyMap()
        coVerify { repo.cambiarEstado(3L, EstadoOportunidad.ACTIVACION_REALIZADA, 5L) }
    }

    "guardarResultado sin cierre, o si el servidor falla, no cambia el estado" {
        val repo = repoBase()
        coEvery { repo.guardarResultado(any(), 5L) } returnsMany listOf(true, false)
        val vm = OportunidadViewModel(repo)
        vm.guardarResultado(DatosResultado(3L, estadoFinal = "Realizada", cerrar = false))
        vm.guardarResultado(DatosResultado(3L, estadoFinal = "Realizada", cerrar = true))
        coVerify(exactly = 0) { repo.cambiarEstado(any(), any(), any()) }
    }

    "confirmarParticipacion cambia el estado a participación confirmada" {
        val repo = repoBase()
        coEvery { repo.cambiarEstado(any(), any(), any()) } returns Unit
        OportunidadViewModel(repo).confirmarParticipacion(4L)
        coVerify { repo.cambiarEstado(4L, EstadoOportunidad.PARTICIPACION_CONFIRMADA, 5L) }
    }

    "guardarCondiciones valida y actualiza el evento de la oportunidad" {
        val repo = repoBase()
        val vm = OportunidadViewModel(repo)
        vm.guardarCondiciones(DatosCondiciones(1L, fechaInicio = "x", espacios = "")).keys.containsAll(listOf("fechaInicio", "espacios")) shouldBe true
        coVerify(exactly = 0) { repo.guardarEvento(any()) }

        coEvery { repo.obtenerEvento(1L) } returns evento(id = 1L)
        val capturado = slot<com.example.myapplication.data.EventoEntity>()
        coEvery { repo.guardarEvento(capture(capturado)) } returns true
        vm.guardarCondiciones(
            DatosCondiciones(1L, "2026-12-01", "2026-12-02", espacios = "8", costo = "90000", requisitos = " Credencial ", condiciones = "Stand 3x3")
        ) shouldBe emptyMap()
        capturado.captured.id shouldBe 1L
        capturado.captured.fechaInicio shouldBe "2026-12-01"
        capturado.captured.espaciosDisponibles shouldBe 8
        capturado.captured.costoReferencial shouldBe 90000L
        capturado.captured.requisitos shouldBe "Credencial"
        capturado.captured.condicionesParticipacion shouldBe "Stand 3x3"
    }

    "guardarCondiciones no hace nada si el evento ya no existe" {
        val repo = repoBase()
        coEvery { repo.obtenerEvento(9L) } returns null
        OportunidadViewModel(repo).guardarCondiciones(DatosCondiciones(9L, espacios = "1")) shouldBe emptyMap()
        coVerify(exactly = 0) { repo.guardarEvento(any()) }
    }

    "adjuntar y eliminar evidencias se delegan en el repositorio con el usuario de la sesión" {
        val repo = repoBase()
        coEvery { repo.adjuntarEvidencia(any(), any(), any(), any(), any()) } returns true
        coEvery { repo.eliminarEvidencia(any(), any()) } returns true
        val vm = OportunidadViewModel(repo)

        vm.adjuntarEvidencia(1L, "foto.jpg", "image/jpeg", byteArrayOf(9))
        vm.eliminarEvidencia(7L)

        coVerify { repo.adjuntarEvidencia(1L, "foto.jpg", "image/jpeg", match { it.size == 1 }, 5L) }
        coVerify { repo.eliminarEvidencia(7L, 5L) }
    }

    "las evidencias de la oportunidad seleccionada se exponen" {
        runTest {
            val repo = repoBase()
            val ev = com.example.myapplication.data.EvidenciaEntity(1, 1, "a.pdf", "application/pdf", 10, "f", null)
            every { repo.observarEvidencias(1L) } returns flowOf(listOf(ev))
            val vm = OportunidadViewModel(repo)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.evidencias.collect {} }
            vm.seleccionar(1L)
            vm.evidencias.value shouldBe listOf(ev)
        }
    }
})
