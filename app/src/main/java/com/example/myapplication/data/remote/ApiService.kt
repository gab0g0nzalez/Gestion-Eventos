package com.example.myapplication.data.remote

import com.example.myapplication.data.model.Post
import com.example.myapplication.data.model.UsuarioExterno
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Esta interfaz define los endpoints HTTP de la API externa (https://jsonplaceholder.typicode.com)
interface ApiService {

    // Define una solicitud GET al endpoint /posts
    @GET("posts")
    suspend fun getPosts(): List<Post>

    // Otros métodos HTTP (Guía 14, punto 11). JSONPlaceholder simula la escritura: responde con el
    // objeto "creado" o "modificado", pero no guarda cambios de forma permanente.
    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): Post

    @POST("posts")
    suspend fun createPost(@Body post: Post): Post

    @PUT("posts/{id}")
    suspend fun updatePost(@Path("id") id: Int, @Body post: Post): Post

    @DELETE("posts/{id}")
    suspend fun deletePost(@Path("id") id: Int)

    // Usuarios de prueba: aportan la organización (empresa) y la comuna (ciudad) del catálogo de eventos
    @GET("users")
    suspend fun getUsers(): List<UsuarioExterno>
}
