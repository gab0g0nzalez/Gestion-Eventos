package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Post
import com.example.myapplication.data.remote.ErroresRed
import com.example.myapplication.repository.PostRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de la API externa (JSONPlaceholder). Está separado de los datos propios de la app:
 * los posts viven solo en memoria y no tocan Room ni los microservicios.
 *
 * La clase es "open" para que las pruebas de UI puedan reemplazar el estado por uno simulado.
 */
open class PostViewModel(private val repository: PostRepository = PostRepository()) : ViewModel() {

    // Flujo mutable que contiene la lista de posts
    private val _postList = MutableStateFlow<List<Post>>(emptyList())

    // Flujo público de solo lectura
    open val postList: StateFlow<List<Post>> = _postList.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    open val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    open val error: StateFlow<String?> = _error.asStateFlow()

    /** Obtiene los datos en segundo plano (GET /posts). */
    open fun fetchPosts() {
        viewModelScope.launch {
            _cargando.value = true
            ejecutar { _postList.value = repository.getPosts() }
            _cargando.value = false
        }
    }

    /** POST /posts. JSONPlaceholder responde con el post "creado" (id 101) pero no lo guarda. */
    open fun crearPost(titulo: String, cuerpo: String): Boolean {
        if (titulo.isBlank() || cuerpo.isBlank()) {
            _error.value = "Ingrese título y contenido"
            return false
        }
        viewModelScope.launch {
            ejecutar {
                val creado = repository.createPost(Post(userId = 1, id = 0, title = titulo.trim(), body = cuerpo.trim()))
                _postList.update { listOf(creado) + it }
            }
        }
        return true
    }

    /** PUT /posts/{id}. */
    open fun editarPost(post: Post, titulo: String, cuerpo: String): Boolean {
        if (titulo.isBlank() || cuerpo.isBlank()) {
            _error.value = "Ingrese título y contenido"
            return false
        }
        viewModelScope.launch {
            ejecutar {
                val editado = repository.updatePost(post.copy(title = titulo.trim(), body = cuerpo.trim()))
                _postList.update { lista -> lista.map { if (it.id == post.id) editado else it } }
            }
        }
        return true
    }

    /** DELETE /posts/{id}. */
    open fun eliminarPost(post: Post) {
        viewModelScope.launch {
            ejecutar {
                repository.deletePost(post.id)
                _postList.update { lista -> lista.filterNot { it.id == post.id } }
            }
        }
    }

    open fun limpiarError() {
        _error.value = null
    }

    private suspend fun ejecutar(bloque: suspend () -> Unit) {
        try {
            _error.value = null
            bloque()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _error.value = ErroresRed.mensaje(e)
        }
    }
}
