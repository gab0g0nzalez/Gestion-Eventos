package com.example.myapplication.model

// Modelo principal que representa el estado del formulario del usuario
data class UsuarioUiState(
    val nombre: String = "",               // Nombre del usuario
    val correo: String = "",               // Correo electrónico
    val clave: String = "",                // Contraseña
    val direccion: String = "",            // Dirección del usuario (se guarda como zona en el servidor)
    val area: String = "",                 // Área de trabajo (el servidor la exige al crear la cuenta)
    val aceptaTerminos: Boolean = false,   // Confirmación de términos
    val errores: UsuarioErrores = UsuarioErrores() // Objeto que contiene los errores por campo
)
