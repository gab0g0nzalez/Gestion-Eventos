package com.example.myapplication.repository

import com.example.myapplication.data.model.EventoExterno
import com.example.myapplication.data.remote.ApiService
import com.example.myapplication.data.remote.RetrofitInstance
import com.example.myapplication.domain.Fechas
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Catálogo de eventos externos (API REST opcional del caso). Usa el servicio de prueba JSONPlaceholder:
 * cada publicación hace de "evento" y su autor aporta la organización y la comuna.
 * La API no trae fechas, así que se generan fechas ficticias a partir de hoy.
 */
class EventosExternosRepository(private val api: ApiService = RetrofitInstance.api) {

    suspend fun catalogo(hoy: String = Fechas.hoy(), maximo: Int = 20): List<EventoExterno> = coroutineScope {
        val posts = async { api.getPosts() }
        val usuarios = async { api.getUsers() }
        val autores = usuarios.await().associateBy { it.id }
        posts.await().take(maximo).map { post ->
            val autor = autores[post.userId]
            EventoExterno(
                id = post.id,
                nombre = post.title.replaceFirstChar { it.uppercase() },
                fecha = Fechas.sumarDias(hoy, 7 + post.id),
                comuna = autor?.address?.city ?: "Sin información",
                organizacion = autor?.company?.name ?: "Sin información"
            )
        }
    }
}
