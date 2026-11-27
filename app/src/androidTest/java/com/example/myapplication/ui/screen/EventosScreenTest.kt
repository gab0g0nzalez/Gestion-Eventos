package com.example.myapplication.ui.screen

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.data.Eliminacion
import com.example.myapplication.data.EventoEntity
import com.example.myapplication.data.TipoOportunidad
import com.example.myapplication.viewmodel.CatalogoViewModel
import io.mockk.any
import io.mockk.every
import io.mockk.mockk
import io.mockk.secondArg
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

class EventosScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val feria = EventoEntity(
        id = 1L,
        nombre = "Feria de prueba",
        tipo = TipoOportunidad.EVENTO_CORPORATIVO,
        descripcion = "",
        fechaInicio = "2026-11-20",
        fechaTermino = "2026-11-20",
        horario = "09:00-18:00",
        ubicacion = "Centro de convenciones",
        comuna = "Santiago",
        region = "RM",
        organizacionId = 1L,
        publicoEsperado = "",
        publicoObjetivo = "",
        cantidadAsistentes = 100,
        condicionesParticipacion = "",
        requisitos = "",
        costoReferencial = 0L,
        espaciosDisponibles = 5,
        observaciones = ""
    )

    /** ViewModel simulado con un evento en la lista. */
    private fun catalogoCon(evento: EventoEntity): CatalogoViewModel {
        val catVm = mockk<CatalogoViewModel>(relaxed = true)
        every { catVm.eventos } returns MutableStateFlow(listOf(evento))
        every { catVm.organizaciones } returns MutableStateFlow(emptyList())
        return catVm
    }

    @Test
    fun el_evento_aparece_en_la_pantalla() {
        val catVm = catalogoCon(feria)

        composeRule.setContent {
            EventosScreen(catVm = catVm, onAtras = {}, onNuevo = {})
        }

        composeRule.onNodeWithText("Feria de prueba").assertIsDisplayed()
    }

    @Test
    fun eliminar_pide_confirmacion_antes_de_borrar() {
        val catVm = catalogoCon(feria)

        composeRule.setContent {
            EventosScreen(catVm = catVm, onAtras = {}, onNuevo = {})
        }

        composeRule.onNodeWithText("Eliminar").performClick()
        composeRule.onNodeWithText("Eliminar evento").assertIsDisplayed()
    }

    @Test
    fun un_evento_con_oportunidades_muestra_el_motivo_del_bloqueo() {
        val catVm = catalogoCon(feria)
        val motivo = "Tiene 2 oportunidad(es) asociada(s). Elimínelas primero."
        every { catVm.eliminarEvento(1L, any()) } answers {
            secondArg<(Eliminacion) -> Unit>().invoke(Eliminacion.Bloqueada(motivo))
        }

        composeRule.setContent {
            EventosScreen(catVm = catVm, onAtras = {}, onNuevo = {})
        }

        composeRule.onNodeWithText("Eliminar").performClick()
        composeRule.onNode(hasText("Eliminar") and hasAnyAncestor(isDialog())).performClick()
        composeRule.onNodeWithText("No se puede eliminar").assertIsDisplayed()
        composeRule.onNodeWithText(motivo).assertIsDisplayed()
    }
}
