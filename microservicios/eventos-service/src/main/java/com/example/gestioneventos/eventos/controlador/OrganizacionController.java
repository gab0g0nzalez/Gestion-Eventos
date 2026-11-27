package com.example.gestioneventos.eventos.controlador;

import com.example.gestioneventos.eventos.modelo.Organizacion;
import com.example.gestioneventos.eventos.servicio.OrganizacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizaciones")
public class OrganizacionController {

    private final OrganizacionService servicio;

    public OrganizacionController(OrganizacionService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Organizacion> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Organizacion obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Organizacion crear(@Valid @RequestBody Organizacion cuerpo) {
        return servicio.crear(cuerpo);
    }

    @PutMapping("/{id}")
    public Organizacion actualizar(@PathVariable Long id, @Valid @RequestBody Organizacion cuerpo) {
        return servicio.actualizar(id, cuerpo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
