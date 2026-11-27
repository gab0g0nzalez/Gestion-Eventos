package com.example.gestioneventos.eventos.controlador;

import com.example.gestioneventos.eventos.modelo.Contacto;
import com.example.gestioneventos.eventos.servicio.ContactoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contactos")
public class ContactoController {

    private final ContactoService servicio;

    public ContactoController(ContactoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Contacto> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Contacto obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Contacto crear(@Valid @RequestBody Contacto cuerpo) {
        return servicio.crear(cuerpo);
    }

    @PutMapping("/{id}")
    public Contacto actualizar(@PathVariable Long id, @Valid @RequestBody Contacto cuerpo) {
        return servicio.actualizar(id, cuerpo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }

    /** Uso interno entre microservicios: marca la fecha del último contacto. */
    @PatchMapping("/{id}/ultimo-contacto")
    public Contacto ultimoContacto(@PathVariable Long id, @RequestParam String fecha) {
        return servicio.registrarUltimoContacto(id, fecha);
    }
}
