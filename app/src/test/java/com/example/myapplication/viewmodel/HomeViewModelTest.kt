package com.example.myapplication.viewmodel

import com.example.myapplication.data.EstadoOportunidad
import com.example.myapplication.data.Repositorio
import com.example.myapplication.domain.Alerta
import com.example.myapplication.domain.TipoAlerta
import com.example.myapplication.data.Prioridad
import com.example.myapplication.oportunidad
import com.example.myapplication.resumen
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    "los indicadores y las alertas se calculan desde el repositorio" {
        runTest {
            val repo = mockk<Repositorio>()
            val alerta = Alerta(TipoAlerta.EVENTO_PROXIMO, "Feria", "Inicia pronto", null)
            every { repo.observarOportunidadesEntidades() } returns flowOf(
                listOf(
                    oportunidad(1, estado = EstadoOportunidad.PARTICIPACION_CONFIRMADA),
                    oportunidad(2, estado = EstadoOportunidad.DESCARTADA)
                )
            )
            every { repo.observarAlertas() } returns flowOf(listOf(alerta))
            every { repo.serviciosSinConexion } returns kotlinx.coroutines.flow.MutableStateFlow(listOf("eventos-service"))
            every { repo.observarResumenOportunidades() } returns flowOf(
                listOf(
                    resumen(1, estado = EstadoOportunidad.PROPUESTA_ENVIADA, prioridad = Prioridad.ALTA, responsableId = null),
                    resumen(2, estado = EstadoOportunidad.ACTIVACION_REALIZADA)
                )
            )
            val vm = HomeViewModel(repo)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.indicadores.collect {} }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.alertas.collect {} }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.supervision.collect {} }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.oportunidades.collect {} }

            vm.indicadores.value.total shouldBe 2
            vm.indicadores.value.confirmadas shouldBe 1
            vm.indicadores.value.descartadas shouldBe 1
            vm.alertas.value shouldBe listOf(alerta)
            vm.sinConexion.value shouldBe listOf("eventos-service")
            vm.oportunidades.value.size shouldBe 2
            vm.supervision.value.sinResponsable shouldBe 1
            vm.supervision.value.altaPrioridadActivas shouldBe 1
        }
    }
})
