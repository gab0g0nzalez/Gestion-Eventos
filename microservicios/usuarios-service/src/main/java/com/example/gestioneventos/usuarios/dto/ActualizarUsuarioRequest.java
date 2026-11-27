package com.example.gestioneventos.usuarios.dto;

import com.example.gestioneventos.usuarios.modelo.Perfil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ActualizarUsuarioRequest(
        @NotBlank(message = "Campo obligatorio") String nombre,
        @NotBlank(message = "Campo obligatorio") String area,
        @NotBlank(message = "Campo obligatorio") String zona,
        @NotNull(message = "Campo obligatorio") Perfil perfil,
        boolean activo) {
}
