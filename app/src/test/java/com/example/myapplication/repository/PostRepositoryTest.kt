package com.example.myapplication.repository

import com.example.myapplication.data.model.Post
import com.example.myapplication.data.remote.ApiService
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest

class PostRepositoryTest : StringSpec({

    val api = mockk<ApiService>()
    val repository = PostRepository(api)
    val post = Post(1, 1, "Título 1", "Cuerpo 1")

    "getPosts devuelve la lista que entrega la API" {
        runTest {
            coEvery { api.getPosts() } returns listOf(post)
            repository.getPosts() shouldBe listOf(post)
        }
    }

    "getPost pide un post por id" {
        runTest {
            coEvery { api.getPost(1) } returns post
            repository.getPost(1) shouldBe post
        }
    }

    "createPost envía el post y devuelve el creado" {
        runTest {
            coEvery { api.createPost(post) } returns post.copy(id = 101)
            repository.createPost(post).id shouldBe 101
        }
    }

    "updatePost usa el id del post en la ruta" {
        runTest {
            coEvery { api.updatePost(1, any()) } returns post.copy(title = "Nuevo")
            repository.updatePost(post).title shouldBe "Nuevo"
            coVerify { api.updatePost(1, post) }
        }
    }

    "deletePost llama a la API con el id" {
        runTest {
            coEvery { api.deletePost(1) } returns Unit
            repository.deletePost(1)
            coVerify(exactly = 1) { api.deletePost(1) }
        }
    }

    "un fallo de la API se propaga al ViewModel" {
        runTest {
            coEvery { api.getPosts() } throws java.io.IOException("sin red")
            val r = runCatching { repository.getPosts() }
            r.isFailure shouldBe true
        }
    }

    "el modelo Post conserva sus campos" {
        post.copy(title = "x") shouldBe Post(1, 1, "x", "Cuerpo 1")
    }
})
