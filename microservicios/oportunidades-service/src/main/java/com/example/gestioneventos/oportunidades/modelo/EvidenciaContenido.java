package com.example.gestioneventos.oportunidades.modelo;

import jakarta.persistence.*;

/** Bytes del archivo. Va en una tabla aparte para que los listados de evidencias sean livianos. */
@Entity
@Table(name = "evidencias_contenido")
public class EvidenciaContenido {

    @Id
    private Long evidenciaId;

    @Lob
    @Column(length = 10_485_760)
    private byte[] datos;

    public EvidenciaContenido() {
    }

    public EvidenciaContenido(Long evidenciaId, byte[] datos) {
        this.evidenciaId = evidenciaId;
        this.datos = datos;
    }

    public Long getEvidenciaId() { return evidenciaId; }
    public void setEvidenciaId(Long evidenciaId) { this.evidenciaId = evidenciaId; }
    public byte[] getDatos() { return datos; }
    public void setDatos(byte[] datos) { this.datos = datos; }
}
