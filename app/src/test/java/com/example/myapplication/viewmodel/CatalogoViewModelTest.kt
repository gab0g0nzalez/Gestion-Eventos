package com.example.myapplication.viewmodel

import com.example.myapplication.contacto
import com.example.myapplication.data.ContactoEntity
import com.example.myapplication.data.Eliminacion
import com.example.myapplication.data.EventoEntity
import com.example.myapplication.data.OrganizacionEntity
import com.example.myapplication.data.Repositorio
import com.example.myapplication.domain.DatosContacto
import com.example.myapplication.domain.DatosEvento
import com.example.myapplication.domain.DatosOrganizacion
import com.example.myapplication.evento
import com.example.myapplication.organizacion
import com.example.myapplication.usuario
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogoViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    fun crear(contactos: List<ContactoEntity> = emptyList()): Pair<CatalogoViewModel, Repositorio> {
        val repo = mockk<Repositorio>()
        every { repo.observarEventos() } returns flowOf(listOf(evento()))
        every { repo.observarOrganizaciones() } returns flowOf(listOf(organizacion()))
        every { repo.observarContactos() } returns flowOf(contactos)
        every { repo.observarUsuarios() } returns flowOf(listOf(usuario()))
        return CatalogoViewModel(repo) to repo
    }

    val eventoValido = DatosEvento(
        nombre = "  Congreso  ", horario = "09:00-18:00", ubicacion = "Centro", comuna = "Santiago", region = "RM",
        organizacionId = 1L, asistentes = "100", espacios = "5", costo = "250000"
    )

    "los catálogos se exponen desde el repositorio" {
        val (vm, _) = crear()
        vm.eventos.value.size shouldBe 1
        vm.organizaciones.value.size shouldBe 1
        vm.contactos.value.size shouldBe 0
        vm.usuarios.value.single().nombre shouldBe "Ejecutivo Demo"
    }

    "guardarEvento inválido devuelve errores y no llama al servidor" {
        val (vm, repo) = crear()
        val errores = vm.guardarEvento(DatosEvento())
        errores.keys.contains("nombre") shouldBe true
        coVerify(exactly = 0) { repo.guardarEvento(any()) }
    }

    "guardarEvento válido crea el evento con id 0 y datos limpios" {
        val (vm, repo) = crear()
        val capturado = slot<EventoEntity>()
        coEvery { repo.guardarEvento(capture(capturado)) } returns true

        vm.guardarEvento(eventoValido) shouldBe emptyMap()

        capturado.captured.id shouldBe 0L
        capturado.captured.nombre shouldBe "Congreso"
        capturado.captured.cantidadAsistentes shouldBe 100
        capturado.captured.costoReferencial shouldBe 250000L
        capturado.captured.espaciosDisponibles shouldBe 5
    }

    "guardarEvento con id existente edita ese evento" {
        val (vm, repo) = crear()
        val capturado = slot<EventoEntity>()
        coEvery { repo.guardarEvento(capture(capturado)) } returns true
        vm.guardarEvento(eventoValido, id = 12L)
        capturado.captured.id shouldBe 12L
    }

    "guardarOrganizacion valida y guarda creando o editando" {
        val (vm, repo) = crear()
        vm.guardarOrganizacion(DatosOrganizacion()).isNotEmpty() shouldBe true
        coVerify(exactly = 0) { repo.guardarOrganizacion(any()) }

        val capturado = slot<OrganizacionEntity>()
        coEvery { repo.guardarOrganizacion(capture(capturado)) } returns true
        val datos = DatosOrganizacion(nombre = " Org ", rubro = "Salud", comuna = "Maipú", region = "RM")
        vm.guardarOrganizacion(datos) shouldBe emptyMap()
        capturado.captured.id shouldBe 0L
        capturado.captured.nombre shouldBe "Org"
        vm.guardarOrganizacion(datos, id = 3L)
        capturado.captured.id shouldBe 3L
    }

    "guardarContacto valida el formulario" {
        val (vm, repo) = crear()
        vm.guardarContacto(DatosContacto()).keys.contains("organizacion") shouldBe true
        coVerify(exactly = 0) { repo.guardarContacto(any()) }
    }

    "guardarContacto nuevo no tiene fecha de último contacto" {
        val (vm, repo) = crear()
        val capturado = slot<ContactoEntity>()
        coEvery { repo.guardarContacto(capture(capturado)) } returns true

        vm.guardarContacto(DatosContacto(nombre = "Ana", organizacionId = 1L, cargo = "Jefe", correo = "a@b.cl")) shouldBe emptyMap()

        capturado.captured.id shouldBe 0L
        capturado.captured.fechaUltimoContacto shouldBe null
    }

    "editar un contacto conserva su fecha de último contacto" {
        val (vm, repo) = crear(contactos = listOf(contacto(id = 3, ultimo = "2026-11-01")))
        val capturado = slot<ContactoEntity>()
        coEvery { repo.guardarContacto(capture(capturado)) } returns true

        vm.guardarContacto(DatosContacto(nombre = "Ana", organizacionId = 1L, cargo = "Jefe", telefono = "123"), id = 3L)

        capturado.captured.id shouldBe 3L
        capturado.captured.fechaUltimoContacto shouldBe "2026-11-01"
    }

    "eliminar entrega el resultado del repositorio a la pantalla" {
        val (vm, repo) = crear()
        coEvery { repo.eliminarEvento(1) } returns Eliminacion.Realizada
        coEvery { repo.eliminarOrganizacion(2) } returns Eliminacion.Bloqueada("Tiene eventos")
        coEvery { repo.eliminarContacto(3) } returns Eliminacion.Bloqueada("Tiene oportunidades")
        val resultados = mutableListOf<Eliminacion>()

        vm.eliminarEvento(1) { resultados += it }
        vm.eliminarOrganizacion(2) { resultados += it }
        vm.eliminarContacto(3) { resultados += it }

        resultados shouldContain Eliminacion.Realizada
        resultados shouldContain Eliminacion.Bloqueada("Tiene eventos")
        resultados shouldContain Eliminacion.Bloqueada("Tiene oportunidades")
    }
})
