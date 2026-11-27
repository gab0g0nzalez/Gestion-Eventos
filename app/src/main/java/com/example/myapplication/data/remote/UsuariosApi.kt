package com.example.myapplication.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** usuarios-service (puerto 8081). */
interface UsuariosApi {

    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): UsuarioDto

    @POST("api/auth/registro")
    suspend fun registro(@Body datos: RegistroRequest): UsuarioDto

    @GET("api/usuarios")
    suspend fun listar(): List<UsuarioDto>
}
