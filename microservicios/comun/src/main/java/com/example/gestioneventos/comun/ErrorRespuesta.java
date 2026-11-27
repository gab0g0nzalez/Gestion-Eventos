package com.example.gestioneventos.comun;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/** Cuerpo JSON que devuelven todos los microservicios cuando una operación falla. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorRespuesta(String mensaje, Map<String, String> detalles) {

    public static ErrorRespuesta de(String mensaje) {
        return new ErrorRespuesta(mensaje, null);
    }
}
