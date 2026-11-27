package com.example.myapplication.repository

import com.example.myapplication.data.model.DireccionExterna
import com.example.myapplication.data.model.EmpresaExterna
import com.example.myapplication.data.model.Post
import com.example.myapplication.data.model.UsuarioExterno
import com.example.myapplication.data.remote.ApiService
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest

class EventosExternosRepositoryTest : StringSpec({

    val api = mockk<ApiService>()
    val repo = EventosExternosRepository(api)
    val usuario = UsuarioExterno(1, "Ana", EmpresaExterna("Org Demo"), DireccionExterna("Santiago"))

    "cada post se convierte en un evento con la organización y comuna de su autor" {
        runTest {
            coEvery { api.getPosts() } returns listOf(Post(1, 3, "titulo del evento", "x"))
            coEvery { api.getUsers() } returns listOf(usuario)

            val e = repo.catalogo(hoy = "2026-11-23").single()

            e.id shouldBe 3
            e.nombre shouldBe "Titulo del evento"
            e.organizacion shouldBe "Org Demo"
            e.comuna shouldBe "Santiago"
            e.fecha shouldBe "2026-12-03" // hoy + 7 + id (ficticia)
        }
    }

    "si no se encuentra al autor se informa sin información" {
        runTest {
            coEvery { api.getPosts() } returns listOf(Post(99, 1, "x", "y"))
            coEvery { api.getUsers() } returns listOf(usuario)
            val e = repo.catalogo(hoy = "2026-11-23").single()
            e.comuna shouldBe "Sin información"
            e.organizacion shouldBe "Sin información"
        }
    }

    "el catálogo se limita a la cantidad máxima pedida" {
        runTest {
            coEvery { api.getPosts() } returns (1..50).map { Post(1, it, "t$it", "b") }
            coEvery { api.getUsers() } returns listOf(usuario)
            repo.catalogo(maximo = 20).size shouldBe 20
        }
    }
})
