package com.example.gestioneventos.oportunidades.controlador;

import com.example.gestioneventos.oportunidades.dto.ConteoRespuesta;
import com.example.gestioneventos.oportunidades.modelo.*;
import com.example.gestioneventos.oportunidades.servicio.OportunidadService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/oportunidades")
public class OportunidadController {

    private final OportunidadService servicio;

    public OportunidadController(OportunidadService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Oportunidad> listar() {
        return servicio.listar();
    }

    /** Uso interno: cuántas oportunidades referencian un evento, una organización o un contacto. */
    @GetMapping("/conteo")
    public ConteoRespuesta contar(@RequestParam(required = false) Long eventoId,
                                  @RequestParam(required = false) Long organizacionId,
                                  @RequestParam(required = false) Long contactoId) {
        return new ConteoRespuesta(servicio.contar(eventoId, organizacionId, contactoId));
    }

    @GetMapping("/{id}")
    public Oportunidad obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Oportunidad crear(@Valid @RequestBody Oportunidad cuerpo, @RequestParam(required = false) Long usuarioId) {
        return servicio.crear(cuerpo, usuarioId);
    }

    @PutMapping("/{id}")
    public Oportunidad actualizar(@PathVariable Long id, @Valid @RequestBody Oportunidad cuerpo,
                                  @RequestParam(required = false) Long usuarioId) {
        return servicio.actualizar(id, cuerpo, usuarioId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }

    @PatchMapping("/{id}/estado")
    public Oportunidad cambiarEstado(@PathVariable Long id, @RequestParam EstadoOportunidad estado,
                                     @RequestParam(required = false) Long usuarioId) {
        return servicio.cambiarEstado(id, estado, usuarioId);
    }

    @PatchMapping("/{id}/prioridad")
    public Oportunidad cambiarPrioridad(@PathVariable Long id, @RequestParam Prioridad prioridad,
                                        @RequestParam(required = false) Long usuarioId) {
        return servicio.cambiarPrioridad(id, prioridad, usuarioId);
    }

    /** Sin responsableId la oportunidad queda sin responsable. */
    @PatchMapping("/{id}/responsable")
    public Oportunidad asignarResponsable(@PathVariable Long id, @RequestParam(required = false) Long responsableId,
                                          @RequestParam(required = false) Long usuarioId) {
        return servicio.asignarResponsable(id, responsableId, usuarioId);
    }

    @PostMapping("/{id}/seguimientos")
    @ResponseStatus(HttpStatus.CREATED)
    public Seguimiento registrarSeguimiento(@PathVariable Long id, @Valid @RequestBody Seguimiento cuerpo,
                                            @RequestParam(required = false) Long usuarioId) {
        return servicio.registrarSeguimiento(id, cuerpo, usuarioId);
    }

    @PostMapping("/{id}/propuestas")
    @ResponseStatus(HttpStatus.CREATED)
    public Propuesta registrarPropuesta(@PathVariable Long id, @Valid @RequestBody Propuesta cuerpo,
                                        @RequestParam(required = false) Long usuarioId) {
        return servicio.registrarPropuesta(id, cuerpo, usuarioId);
    }

    @PutMapping("/{id}/resultado")
    public Resultado guardarResultado(@PathVariable Long id, @Valid @RequestBody Resultado cuerpo,
                                      @RequestParam(required = false) Long usuarioId) {
        return servicio.guardarResultado(id, cuerpo, usuarioId);
    }
}
