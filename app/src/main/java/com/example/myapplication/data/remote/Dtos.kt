package com.example.myapplication.data.remote

import com.example.myapplication.data.Perfil
import com.example.myapplication.data.UsuarioEntity

/** Cuerpos de petición y respuesta de los microservicios (los nombres coinciden con el JSON del servidor). */

data class LoginRequest(val correo: String, val clave: String)

data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val clave: String,
    val area: String,
    val zona: String
)

data class RespuestaRequest(val respuesta: String)

/** El servidor nunca envía la clave; por eso el usuario remoto no es una entidad de Room. */
data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val correo: String,
    val perfil: Perfil,
    val area: String,
    val zona: String,
    val activo: Boolean,
    val fechaCreacion: String,
    val fechaActualizacion: String
) {
    fun aEntidad() = UsuarioEntity(
        id = id,
        nombre = nombre,
        correo = correo,
        claveHash = "", // la clave nunca se guarda en el teléfono
        perfil = perfil,
        area = area,
        zona = zona,
        activo = activo,
        fechaCreacion = fechaCreacion,
        fechaActualizacion = fechaActualizacion
    )
}

/** Formato de error de los microservicios: {"mensaje": "...", "detalles": {"campo": "..."}}. */
data class ErrorDto(val mensaje: String?, val detalles: Map<String, String>? = null)
