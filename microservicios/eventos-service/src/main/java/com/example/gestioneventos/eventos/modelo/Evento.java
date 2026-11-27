package com.example.gestioneventos.eventos.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "eventos")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Campo obligatorio")
    private String nombre;

    @NotNull(message = "Campo obligatorio")
    @Enumerated(EnumType.STRING)
    private TipoOportunidad tipo;

    @Column(length = 1000)
    private String descripcion;

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Use formato AAAA-MM-DD")
    private String fechaInicio;

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Use formato AAAA-MM-DD")
    private String fechaTermino;

    @NotBlank(message = "Campo obligatorio")
    private String horario;

    @NotBlank(message = "Campo obligatorio")
    private String ubicacion;

    @NotBlank(message = "Campo obligatorio")
    private String comuna;

    @NotBlank(message = "Campo obligatorio")
    private String region;

    @NotNull(message = "Campo obligatorio")
    private Long organizacionId;

    private String publicoEsperado;

    private String publicoObjetivo;

    @Min(value = 0, message = "Debe ser mayor o igual a 0")
    private int cantidadAsistentes;

    @Column(length = 1000)
    private String condicionesParticipacion;

    @Column(length = 1000)
    private String requisitos;

    @Min(value = 0, message = "Debe ser mayor o igual a 0")
    private long costoReferencial;

    @Min(value = 0, message = "Debe ser mayor o igual a 0")
    private int espaciosDisponibles;

    @Column(length = 1000)
    private String observaciones;

    public Evento() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoOportunidad getTipo() {
        return tipo;
    }

    public void setTipo(TipoOportunidad tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaTermino() {
        return fechaTermino;
    }

    public void setFechaTermino(String fechaTermino) {
        this.fechaTermino = fechaTermino;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getComuna() {
        return comuna;
    }

    public void setComuna(String comuna) {
        this.comuna = comuna;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public Long getOrganizacionId() {
        return organizacionId;
    }

    public void setOrganizacionId(Long organizacionId) {
        this.organizacionId = organizacionId;
    }

    public String getPublicoEsperado() {
        return publicoEsperado;
    }

    public void setPublicoEsperado(String publicoEsperado) {
        this.publicoEsperado = publicoEsperado;
    }

    public String getPublicoObjetivo() {
        return publicoObjetivo;
    }

    public void setPublicoObjetivo(String publicoObjetivo) {
        this.publicoObjetivo = publicoObjetivo;
    }

    public int getCantidadAsistentes() {
        return cantidadAsistentes;
    }

    public void setCantidadAsistentes(int cantidadAsistentes) {
        this.cantidadAsistentes = cantidadAsistentes;
    }

    public String getCondicionesParticipacion() {
        return condicionesParticipacion;
    }

    public void setCondicionesParticipacion(String condicionesParticipacion) {
        this.condicionesParticipacion = condicionesParticipacion;
    }

    public String getRequisitos() {
        return requisitos;
    }

    public void setRequisitos(String requisitos) {
        this.requisitos = requisitos;
    }

    public long getCostoReferencial() {
        return costoReferencial;
    }

    public void setCostoReferencial(long costoReferencial) {
        this.costoReferencial = costoReferencial;
    }

    public int getEspaciosDisponibles() {
        return espaciosDisponibles;
    }

    public void setEspaciosDisponibles(int espaciosDisponibles) {
        this.espaciosDisponibles = espaciosDisponibles;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
