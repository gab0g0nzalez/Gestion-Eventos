package com.example.gestioneventos.usuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// scanBasePackages incluye el módulo "comun" (manejador global de errores).
@SpringBootApplication(scanBasePackages = "com.example.gestioneventos")
public class UsuariosApplication {

    public static void main(String[] args) {
        SpringApplication.run(UsuariosApplication.class, args);
    }
}
