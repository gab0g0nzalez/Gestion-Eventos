package com.example.myapplication.data.remote

import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

/** Convierte fallas de red o respuestas de error en un mensaje comprensible para el usuario. */
object ErroresRed {

    private val gson = Gson()

    const val SIN_CONEXION =
        "No hay conexión con el servidor. Verifique que los microservicios estén activos y la dirección configurada."

    fun mensaje(e: Throwable): String = when (e) {
        is HttpException -> mensajeHttp(e)
        is IOException -> SIN_CONEXION
        else -> e.message ?: "Error inesperado"
    }

    fun esConflicto(e: Throwable): Boolean = e is HttpException && e.code() == 409

    private fun mensajeHttp(e: HttpException): String {
        val cuerpo = try {
            e.response()?.errorBody()?.string()
        } catch (_: IOException) {
            null
        }
        val error = try {
            gson.fromJson(cuerpo, ErrorDto::class.java)
        } catch (_: Exception) {
            null
        }
        val principal = error?.mensaje
        val detalles = error?.detalles?.values?.joinToString(", ")
        return when {
            principal != null && !detalles.isNullOrBlank() -> "$principal: $detalles"
            principal != null -> principal
            else -> "El servidor respondió con error ${e.code()}"
        }
    }
}
