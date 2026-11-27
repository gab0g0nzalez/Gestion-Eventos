package com.example.gestioneventos.usuarios.controlador;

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
                "servicio", "usuarios-service",
                "estado", "activo",
                "puerto", 8081,
                "endpoints", List.of("/api/auth/login (POST)", "/api/auth/registro (POST)", "/api/usuarios"));
    }
}
