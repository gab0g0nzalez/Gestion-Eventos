package com.example.gestioneventos.oportunidades.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "propuestas")
public class Propuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long oportunidadId;

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Use formato AAAA-MM-DD")
    private String fechaEnvio;

    @NotBlank(message = "Campo obligatorio")
    @Column(length = 1000)
    private String descripcion;

    @Column(length = 1000)
    private String condicionesParticipacion;

    @Min(value = 0, message = "Debe ser mayor o igual a 0")
    private long costoReferencial;

    private boolean respondida;

    @Column(length = 1000)
    private String respuesta;

    public Propuesta() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOportunidadId() {
        return oportunidadId;
    }

    public void setOportunidadId(Long oportunidadId) {
        this.oportunidadId = oportunidadId;
    }

    public String getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(String fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCondicionesParticipacion() {
        return condicionesParticipacion;
    }

    public void setCondicionesParticipacion(String condicionesParticipacion) {
        this.condicionesParticipacion = condicionesParticipacion;
    }

    public long getCostoReferencial() {
        return costoReferencial;
    }

    public void setCostoReferencial(long costoReferencial) {
        this.costoReferencial = costoReferencial;
    }

    public boolean isRespondida() {
        return respondida;
    }

    public void setRespondida(boolean respondida) {
        this.respondida = respondida;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public void setRespuesta(String respuesta) {
        this.respuesta = respuesta;
    }
}
