package com.example.myapplication.ui.screens

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.ui.screen.ResumenScreen
import com.example.myapplication.viewmodel.UsuarioViewModel
import org.junit.Rule
import org.junit.Test

/** Prueba de interfaz de la pantalla de resumen (Guía 11). */
class ResumenScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun muestra_los_datos_ingresados_con_la_clave_oculta() {
        val vm = UsuarioViewModel().apply {
            onNombreChange("Ana")
            onCorreoChange("ana@ejemplo.com")
            onClaveChange("123456")
            onDireccionChange("Santiago")
            onAceptarTerminosChange(true)
        }

        composeRule.setContent { ResumenScreen(vm) }

        composeRule.onNodeWithText("Nombre: Ana").assertIsDisplayed()
        composeRule.onNodeWithText("Correo: ana@ejemplo.com").assertIsDisplayed()
        composeRule.onNodeWithText("Contraseña: ******").assertIsDisplayed()
        composeRule.onNodeWithText("Términos: Aceptados").assertIsDisplayed()
    }
}
