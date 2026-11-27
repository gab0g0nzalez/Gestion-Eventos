package com.example.gestioneventos.oportunidades.controlador;

import com.example.gestioneventos.oportunidades.dto.RespuestaRequest;
import com.example.gestioneventos.oportunidades.modelo.Historial;
import com.example.gestioneventos.oportunidades.modelo.Propuesta;
import com.example.gestioneventos.oportunidades.modelo.Resultado;
import com.example.gestioneventos.oportunidades.modelo.Seguimiento;
import com.example.gestioneventos.oportunidades.servicio.OportunidadService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Listados globales (la app los sincroniza de una vez) y respuesta a propuestas. */
@RestController
@RequestMapping("/api")
public class ConsultasController {

    private final OportunidadService servicio;

    public ConsultasController(OportunidadService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/seguimientos")
    public List<Seguimiento> seguimientos() {
        return servicio.listarSeguimientos();
    }

    @GetMapping("/propuestas")
    public List<Propuesta> propuestas() {
        return servicio.listarPropuestas();
    }

    @GetMapping("/historial")
    public List<Historial> historial() {
        return servicio.listarHistorial();
    }

    @GetMapping("/resultados")
    public List<Resultado> resultados() {
        return servicio.listarResultados();
    }

    @PatchMapping("/propuestas/{id}/respuesta")
    public Propuesta responder(@PathVariable Long id, @Valid @RequestBody RespuestaRequest cuerpo,
                               @RequestParam(required = false) Long usuarioId) {
        return servicio.responderPropuesta(id, cuerpo.respuesta(), usuarioId);
    }
}
