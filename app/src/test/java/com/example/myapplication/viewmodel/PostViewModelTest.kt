package com.example.myapplication.viewmodel

import com.example.myapplication.data.model.Post
import com.example.myapplication.data.remote.ErroresRed
import com.example.myapplication.repository.PostRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PostViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val p1 = Post(1, 1, "Título 1", "Cuerpo 1")
    val p2 = Post(1, 2, "Título 2", "Cuerpo 2")

    "fetchPosts carga la lista desde el repositorio" {
        val repo = mockk<PostRepository>()
        coEvery { repo.getPosts() } returns listOf(p1, p2)
        val vm = PostViewModel(repo)

        vm.fetchPosts()

        vm.postList.value shouldBe listOf(p1, p2)
        vm.cargando.value shouldBe false
        vm.error.value shouldBe null
    }

    "fetchPosts informa el error cuando no hay conexión" {
        val repo = mockk<PostRepository>()
        coEvery { repo.getPosts() } throws IOException("sin red")
        val vm = PostViewModel(repo)

        vm.fetchPosts()

        vm.postList.value shouldBe emptyList()
        vm.error.value shouldBe ErroresRed.SIN_CONEXION
        vm.cargando.value shouldBe false
    }

    "limpiarError borra el mensaje" {
        val repo = mockk<PostRepository>()
        coEvery { repo.getPosts() } throws IOException()
        val vm = PostViewModel(repo)
        vm.fetchPosts()
        vm.limpiarError()
        vm.error.value shouldBe null
    }

    "crearPost rechaza título o contenido vacíos sin llamar a la API" {
        val repo = mockk<PostRepository>()
        val vm = PostViewModel(repo)

        vm.crearPost(" ", "cuerpo") shouldBe false
        vm.crearPost("titulo", "") shouldBe false

        vm.error.value shouldBe "Ingrese título y contenido"
        coVerify(exactly = 0) { repo.createPost(any()) }
    }

    "crearPost agrega el post devuelto al comienzo de la lista" {
        val repo = mockk<PostRepository>()
        coEvery { repo.getPosts() } returns listOf(p1)
        coEvery { repo.createPost(any()) } returns Post(1, 101, "Nuevo", "Texto")
        val vm = PostViewModel(repo)
        vm.fetchPosts()

        vm.crearPost("  Nuevo ", " Texto ") shouldBe true

        vm.postList.value.map { it.id } shouldBe listOf(101, 1)
        coVerify { repo.createPost(match { it.title == "Nuevo" && it.body == "Texto" }) }
    }

    "crearPost informa el error si la API falla" {
        val repo = mockk<PostRepository>()
        coEvery { repo.createPost(any()) } throws IOException()
        val vm = PostViewModel(repo)

        vm.crearPost("a", "b")

        vm.error.value shouldBe ErroresRed.SIN_CONEXION
        vm.postList.value shouldBe emptyList()
    }

    "editarPost reemplaza el post en la lista" {
        val repo = mockk<PostRepository>()
        coEvery { repo.getPosts() } returns listOf(p1, p2)
        coEvery { repo.updatePost(any()) } answers { firstArg() }
        val vm = PostViewModel(repo)
        vm.fetchPosts()

        vm.editarPost(p1, "Editado", "Otro cuerpo") shouldBe true

        vm.postList.value.first { it.id == 1 }.title shouldBe "Editado"
        vm.postList.value.first { it.id == 2 } shouldBe p2
    }

    "editarPost valida los campos y informa errores de la API" {
        val repo = mockk<PostRepository>()
        val vm = PostViewModel(repo)
        vm.editarPost(p1, "", "x") shouldBe false
        vm.error.value shouldBe "Ingrese título y contenido"

        coEvery { repo.updatePost(any()) } throws IOException()
        vm.editarPost(p1, "a", "b")
        vm.error.value shouldBe ErroresRed.SIN_CONEXION
    }

    "eliminarPost quita el post de la lista" {
        val repo = mockk<PostRepository>()
        coEvery { repo.getPosts() } returns listOf(p1, p2)
        coEvery { repo.deletePost(1) } returns Unit
        val vm = PostViewModel(repo)
        vm.fetchPosts()

        vm.eliminarPost(p1)

        vm.postList.value shouldBe listOf(p2)
    }

    "eliminarPost conserva la lista si la API falla" {
        val repo = mockk<PostRepository>()
        coEvery { repo.getPosts() } returns listOf(p1)
        coEvery { repo.deletePost(1) } throws IOException()
        val vm = PostViewModel(repo)
        vm.fetchPosts()

        vm.eliminarPost(p1)

        vm.postList.value shouldBe listOf(p1)
        vm.error.value shouldBe ErroresRed.SIN_CONEXION
    }
})
