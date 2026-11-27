package com.example.gestioneventos.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Campo obligatorio") String correo,
        @NotBlank(message = "Campo obligatorio") String clave) {
}
