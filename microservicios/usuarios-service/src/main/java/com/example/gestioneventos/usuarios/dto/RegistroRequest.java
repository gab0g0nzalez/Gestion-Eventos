package com.example.gestioneventos.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank(message = "Campo obligatorio") String nombre,
        @NotBlank(message = "Campo obligatorio") @Email(message = "Correo inválido") String correo,
        @NotBlank(message = "Campo obligatorio") @Size(min = 6, message = "Debe tener al menos 6 caracteres") String clave,
        @NotBlank(message = "Campo obligatorio") String area,
        @NotBlank(message = "Campo obligatorio") String zona) {
}
