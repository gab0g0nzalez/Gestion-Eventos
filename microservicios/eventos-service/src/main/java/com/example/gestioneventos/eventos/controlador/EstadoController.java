package com.example.gestioneventos.eventos.controlador;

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
                "servicio", "eventos-service",
                "estado", "activo",
                "puerto", 8082,
                "endpoints", List.of("/api/organizaciones", "/api/eventos", "/api/contactos"));
    }
}
