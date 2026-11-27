package com.example.myapplication.repository

import com.example.myapplication.data.model.Post
import com.example.myapplication.data.remote.ApiService
import com.example.myapplication.data.remote.RetrofitInstance

// Este repositorio se encarga de acceder a los datos de la API externa usando Retrofit.
// El servicio se recibe por parámetro para poder reemplazarlo por un mock en las pruebas unitarias.
class PostRepository(private val api: ApiService = RetrofitInstance.api) {

    // Función que obtiene los posts desde la API
    suspend fun getPosts(): List<Post> = api.getPosts()

    suspend fun getPost(id: Int): Post = api.getPost(id)

    suspend fun createPost(post: Post): Post = api.createPost(post)

    suspend fun updatePost(post: Post): Post = api.updatePost(post.id, post)

    suspend fun deletePost(id: Int) = api.deletePost(id)
}
