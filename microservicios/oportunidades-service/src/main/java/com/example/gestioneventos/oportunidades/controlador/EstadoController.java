package com.example.gestioneventos.oportunidades.controlador;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Página de estado: sirve para comprobar desde el navegador que el servicio está activo. */
@RestController
public class EstadoController {

    @GetMapping("/")
    public Map<String, Object> estado() {
        return Map.of(
                "servicio", "oportunidades-service",
                "estado", "activo",
                "puerto", 8083,
                "endpoints", List.of("/api/oportunidades", "/api/seguimientos", "/api/propuestas", "/api/historial", "/api/resultados", "/api/evidencias"));
    }
}
