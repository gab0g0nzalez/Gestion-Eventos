package com.example.gestioneventos.oportunidades.controlador;

import com.example.gestioneventos.oportunidades.modelo.Evidencia;
import com.example.gestioneventos.oportunidades.servicio.OportunidadService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/** Evidencias de la activación: fotos y documentos adjuntos a una oportunidad. */
@RestController
@RequestMapping("/api")
public class EvidenciaController {

    private final OportunidadService servicio;

    public EvidenciaController(OportunidadService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/evidencias")
    public List<Evidencia> listar() {
        return servicio.listarEvidencias();
    }

    @PostMapping(path = "/oportunidades/{id}/evidencias", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Evidencia subir(@PathVariable Long id, @RequestParam("archivo") MultipartFile archivo,
                           @RequestParam(required = false) Long usuarioId) throws IOException {
        return servicio.adjuntarEvidencia(id, archivo.getOriginalFilename(), archivo.getContentType(),
                archivo.getBytes(), usuarioId);
    }

    @GetMapping("/evidencias/{id}/archivo")
    public ResponseEntity<byte[]> descargar(@PathVariable Long id) {
        Evidencia meta = servicio.obtenerEvidencia(id);
        byte[] datos = servicio.contenidoEvidencia(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(meta.getTipoContenido()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(meta.getNombreArchivo()).build().toString())
                .body(datos);
    }

    @DeleteMapping("/evidencias/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, @RequestParam(required = false) Long usuarioId) {
        servicio.eliminarEvidencia(id, usuarioId);
    }
}
