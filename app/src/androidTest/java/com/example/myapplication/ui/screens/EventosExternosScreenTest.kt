package com.example.myapplication.ui.screens

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.data.model.EventoExterno
import com.example.myapplication.viewmodel.EventosExternosViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

class EventosExternosScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun muestra_los_datos_del_catalogo_externo() {
        val vm = mockk<EventosExternosViewModel>(relaxed = true)
        every { vm.eventos } returns MutableStateFlow(
            listOf(EventoExterno(7, "Feria Demo", "2026-12-01", "Santiago", "Org Demo"))
        )
        every { vm.cargando } returns MutableStateFlow(false)
        every { vm.error } returns MutableStateFlow(null)

        composeRule.setContent { EventosExternosScreen(viewModel = vm) }

        composeRule.onNodeWithText("Evento: Feria Demo").assertIsDisplayed()
        composeRule.onNodeWithText("ID del evento: 7").assertIsDisplayed()
        composeRule.onNodeWithText("Comuna / ubicación: Santiago").assertIsDisplayed()
        composeRule.onNodeWithText("Organización: Org Demo").assertIsDisplayed()
    }
}
