package com.example.gestioneventos.usuarios.controlador;

import com.example.gestioneventos.usuarios.dto.LoginRequest;
import com.example.gestioneventos.usuarios.dto.RegistroRequest;
import com.example.gestioneventos.usuarios.dto.UsuarioDto;
import com.example.gestioneventos.usuarios.servicio.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService servicio;

    public AuthController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioDto registro(@Valid @RequestBody RegistroRequest datos) {
        return UsuarioDto.de(servicio.registrar(datos));
    }

    @PostMapping("/login")
    public UsuarioDto login(@Valid @RequestBody LoginRequest datos) {
        return UsuarioDto.de(servicio.iniciarSesion(datos));
    }
}
