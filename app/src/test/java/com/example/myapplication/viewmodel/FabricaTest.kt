package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import com.example.myapplication.data.Repositorio
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class FabricaTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val repo = mockk<Repositorio>(relaxed = true).also {
        every { it.usuarioActual() } returns flowOf(null)
        every { it.observarEventos() } returns flowOf(emptyList())
        every { it.observarOrganizaciones() } returns flowOf(emptyList())
        every { it.observarContactos() } returns flowOf(emptyList())
        every { it.observarUsuarios() } returns flowOf(emptyList())
        every { it.observarResumenOportunidades() } returns flowOf(emptyList())
        every { it.observarOportunidadesEntidades() } returns flowOf(emptyList())
        every { it.observarAlertas() } returns flowOf(emptyList())
    }

    "la fábrica crea cada ViewModel de la app" {
        val fabrica = Fabrica(repo)
        fabrica.create(AuthViewModel::class.java).shouldBeInstanceOf<AuthViewModel>()
        fabrica.create(HomeViewModel::class.java).shouldBeInstanceOf<HomeViewModel>()
        fabrica.create(OportunidadViewModel::class.java).shouldBeInstanceOf<OportunidadViewModel>()
        fabrica.create(CatalogoViewModel::class.java).shouldBeInstanceOf<CatalogoViewModel>()
    }

    "la fábrica rechaza ViewModels desconocidos" {
        class Otro : ViewModel()
        shouldThrow<IllegalArgumentException> { Fabrica(repo).create(Otro::class.java) }
    }
})
