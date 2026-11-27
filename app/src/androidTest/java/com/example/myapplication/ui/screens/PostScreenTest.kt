package com.example.myapplication.ui.screens

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.myapplication.data.model.Post
import com.example.myapplication.viewmodel.PostViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

/** Prueba de interfaz de la pantalla de la API externa (Guía 15). */
class PostScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun viewModelCon(posts: List<Post>, error: String? = null): PostViewModel {
        val vm = mockk<PostViewModel>(relaxed = true)
        every { vm.postList } returns MutableStateFlow(posts)
        every { vm.cargando } returns MutableStateFlow(false)
        every { vm.error } returns MutableStateFlow(error)
        return vm
    }

    @Test
    fun muestra_el_titulo_del_post() {
        val vm = viewModelCon(listOf(Post(1, 1, "Título 1", "Contenido 1")))

        composeRule.setContent { PostScreen(viewModel = vm) }

        composeRule.onNodeWithText("Título: Título 1").assertIsDisplayed()
    }

    @Test
    fun muestra_varios_posts() {
        val vm = viewModelCon(listOf(Post(1, 1, "Primero", "a"), Post(1, 2, "Segundo", "b")))

        composeRule.setContent { PostScreen(viewModel = vm) }

        composeRule.onNodeWithText("Título: Primero").assertIsDisplayed()
        composeRule.onNodeWithText("Título: Segundo").assertIsDisplayed()
    }

    @Test
    fun muestra_el_mensaje_de_error_de_la_api() {
        val vm = viewModelCon(emptyList(), error = "No hay conexión con el servidor")

        composeRule.setContent { PostScreen(viewModel = vm) }

        composeRule.onNodeWithText("No hay conexión con el servidor", substring = true).assertIsDisplayed()
    }
}
