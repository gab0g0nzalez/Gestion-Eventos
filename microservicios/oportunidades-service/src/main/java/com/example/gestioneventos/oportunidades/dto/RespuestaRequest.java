package com.example.gestioneventos.oportunidades.dto;

import jakarta.validation.constraints.NotBlank;

public record RespuestaRequest(@NotBlank(message = "Campo obligatorio") String respuesta) {
}
