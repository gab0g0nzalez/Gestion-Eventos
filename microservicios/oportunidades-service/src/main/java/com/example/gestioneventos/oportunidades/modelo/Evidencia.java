package com.example.gestioneventos.oportunidades.modelo;

import jakarta.persistence.*;

/** Metadatos de un archivo adjunto (foto o documento) de una oportunidad. El contenido va aparte. */
@Entity
@Table(name = "evidencias")
public class Evidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long oportunidadId;

    private String nombreArchivo;

    private String tipoContenido;

    private long tamano;

    private String fecha;

    private Long usuarioId;

    public Evidencia() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOportunidadId() { return oportunidadId; }
    public void setOportunidadId(Long oportunidadId) { this.oportunidadId = oportunidadId; }
    public String getNombreArchivo() { return nombreArchivo; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }
    public String getTipoContenido() { return tipoContenido; }
    public void setTipoContenido(String tipoContenido) { this.tipoContenido = tipoContenido; }
    public long getTamano() { return tamano; }
    public void setTamano(long tamano) { this.tamano = tamano; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
}
