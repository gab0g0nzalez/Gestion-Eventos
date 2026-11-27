package com.example.myapplication.data.remote

import com.example.myapplication.data.ContactoEntity
import com.example.myapplication.data.EventoEntity
import com.example.myapplication.data.OrganizacionEntity
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** eventos-service (puerto 8082): organizaciones, eventos y contactos. Los DELETE responden 409 si hay dependencias. */
interface EventosApi {

    @GET("api/organizaciones")
    suspend fun organizaciones(): List<OrganizacionEntity>

    @POST("api/organizaciones")
    suspend fun crearOrganizacion(@Body organizacion: OrganizacionEntity): OrganizacionEntity

    @PUT("api/organizaciones/{id}")
    suspend fun actualizarOrganizacion(@Path("id") id: Long, @Body organizacion: OrganizacionEntity): OrganizacionEntity

    @DELETE("api/organizaciones/{id}")
    suspend fun eliminarOrganizacion(@Path("id") id: Long)

    @GET("api/eventos")
    suspend fun eventos(): List<EventoEntity>

    @POST("api/eventos")
    suspend fun crearEvento(@Body evento: EventoEntity): EventoEntity

    @PUT("api/eventos/{id}")
    suspend fun actualizarEvento(@Path("id") id: Long, @Body evento: EventoEntity): EventoEntity

    @DELETE("api/eventos/{id}")
    suspend fun eliminarEvento(@Path("id") id: Long)

    @GET("api/contactos")
    suspend fun contactos(): List<ContactoEntity>

    @POST("api/contactos")
    suspend fun crearContacto(@Body contacto: ContactoEntity): ContactoEntity

    @PUT("api/contactos/{id}")
    suspend fun actualizarContacto(@Path("id") id: Long, @Body contacto: ContactoEntity): ContactoEntity

    @DELETE("api/contactos/{id}")
    suspend fun eliminarContacto(@Path("id") id: Long)
}
