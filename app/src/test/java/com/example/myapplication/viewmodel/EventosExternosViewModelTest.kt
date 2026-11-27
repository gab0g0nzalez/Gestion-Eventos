package com.example.myapplication.viewmodel

import com.example.myapplication.data.model.EventoExterno
import com.example.myapplication.data.remote.ErroresRed
import com.example.myapplication.repository.EventosExternosRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class EventosExternosViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val evento = EventoExterno(1, "Feria", "2026-12-01", "Santiago", "Org Demo")

    "cargar expone el catálogo" {
        val repo = mockk<EventosExternosRepository>()
        coEvery { repo.catalogo(any(), any()) } returns listOf(evento)
        val vm = EventosExternosViewModel(repo)
        vm.cargar()
        vm.eventos.value shouldBe listOf(evento)
        vm.cargando.value shouldBe false
        vm.error.value shouldBe null
    }

    "cargar informa el error de red" {
        val repo = mockk<EventosExternosRepository>()
        coEvery { repo.catalogo(any(), any()) } throws IOException()
        val vm = EventosExternosViewModel(repo)
        vm.cargar()
        vm.error.value shouldBe ErroresRed.SIN_CONEXION
        vm.eventos.value shouldBe emptyList()
        vm.cargando.value shouldBe false
    }
})
