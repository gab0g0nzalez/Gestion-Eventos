package com.example.gestioneventos.usuarios.controlador;

import com.example.gestioneventos.usuarios.dto.ActualizarUsuarioRequest;
import com.example.gestioneventos.usuarios.dto.UsuarioDto;
import com.example.gestioneventos.usuarios.servicio.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<UsuarioDto> listar() {
        return servicio.listar().stream().map(UsuarioDto::de).toList();
    }

    @GetMapping("/{id}")
    public UsuarioDto obtener(@PathVariable Long id) {
        return UsuarioDto.de(servicio.obtener(id));
    }

    @PutMapping("/{id}")
    public UsuarioDto actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarUsuarioRequest datos) {
        return UsuarioDto.de(servicio.actualizar(id, datos));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
