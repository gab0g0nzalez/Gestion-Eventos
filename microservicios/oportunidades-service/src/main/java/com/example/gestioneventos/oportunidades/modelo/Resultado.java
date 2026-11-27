package com.example.gestioneventos.oportunidades.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "resultados")
public class Resultado {

    @Id
    private Long oportunidadId;

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Use formato AAAA-MM-DD")
    private String fechaRealizacion;

    @NotBlank(message = "Campo obligatorio")
    private String estadoFinal;

    @Min(0)
    private int cantidadAsistentes;

    @Min(0)
    private int contactosGenerados;

    @Min(0)
    private int personasInteresadas;

    @Min(0)
    private int inscripciones;

    @Column(length = 1000)
    private String observaciones;

    @Column(length = 1000)
    private String evaluacion;

    @Column(length = 1000)
    private String aprendizajes;

    public Resultado() {
    }

    public Long getOportunidadId() {
        return oportunidadId;
    }

    public void setOportunidadId(Long oportunidadId) {
        this.oportunidadId = oportunidadId;
    }

    public String getFechaRealizacion() {
        return fechaRealizacion;
    }

    public void setFechaRealizacion(String fechaRealizacion) {
        this.fechaRealizacion = fechaRealizacion;
    }

    public String getEstadoFinal() {
        return estadoFinal;
    }

    public void setEstadoFinal(String estadoFinal) {
        this.estadoFinal = estadoFinal;
    }

    public int getCantidadAsistentes() {
        return cantidadAsistentes;
    }

    public void setCantidadAsistentes(int cantidadAsistentes) {
        this.cantidadAsistentes = cantidadAsistentes;
    }

    public int getContactosGenerados() {
        return contactosGenerados;
    }

    public void setContactosGenerados(int contactosGenerados) {
        this.contactosGenerados = contactosGenerados;
    }

    public int getPersonasInteresadas() {
        return personasInteresadas;
    }

    public void setPersonasInteresadas(int personasInteresadas) {
        this.personasInteresadas = personasInteresadas;
    }

    public int getInscripciones() {
        return inscripciones;
    }

    public void setInscripciones(int inscripciones) {
        this.inscripciones = inscripciones;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getEvaluacion() {
        return evaluacion;
    }

    public void setEvaluacion(String evaluacion) {
        this.evaluacion = evaluacion;
    }

    public String getAprendizajes() {
        return aprendizajes;
    }

    public void setAprendizajes(String aprendizajes) {
        this.aprendizajes = aprendizajes;
    }
}
