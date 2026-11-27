package com.example.myapplication.data.model

/** Evento del catálogo externo de prueba (solo se consulta; no se guarda en Room ni en los microservicios). */
data class EventoExterno(
    val id: Int,
    val nombre: String,
    val fecha: String,
    val comuna: String,
    val organizacion: String
)

// Respuesta de GET /users de JSONPlaceholder (solo los campos que se usan)
data class UsuarioExterno(
    val id: Int,
    val name: String,
    val company: EmpresaExterna? = null,
    val address: DireccionExterna? = null
)

data class EmpresaExterna(val name: String)

data class DireccionExterna(val city: String)
