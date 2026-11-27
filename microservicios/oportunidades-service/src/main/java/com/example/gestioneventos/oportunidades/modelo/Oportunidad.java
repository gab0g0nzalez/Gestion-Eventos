package com.example.gestioneventos.oportunidades.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "oportunidades")
public class Oportunidad {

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

    private String fuenteInformacion;

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Use formato AAAA-MM-DD")
    private String fechaDeteccion;

    private Long responsableId;

    @NotNull(message = "Campo obligatorio")
    @Enumerated(EnumType.STRING)
    private Prioridad prioridad;

    @Min(value = 1, message = "Debe estar entre 1 y 5")
    @Max(value = 5, message = "Debe estar entre 1 y 5")
    private int potencialComercial;

    @Min(value = 1, message = "Debe estar entre 1 y 5")
    @Max(value = 5, message = "Debe estar entre 1 y 5")
    private int afinidadPublico;

    @NotNull(message = "Campo obligatorio")
    @Enumerated(EnumType.STRING)
    private EstadoOportunidad estado;

    @NotNull(message = "Campo obligatorio")
    private Long eventoId;

    private Long organizacionId;

    private Long contactoId;

    private String fechaUltimaActualizacion;

    @Column(length = 1000)
    private String observaciones;

    private Long creadoPorId;

    public Oportunidad() {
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

    public String getFuenteInformacion() {
        return fuenteInformacion;
    }

    public void setFuenteInformacion(String fuenteInformacion) {
        this.fuenteInformacion = fuenteInformacion;
    }

    public String getFechaDeteccion() {
        return fechaDeteccion;
    }

    public void setFechaDeteccion(String fechaDeteccion) {
        this.fechaDeteccion = fechaDeteccion;
    }

    public Long getResponsableId() {
        return responsableId;
    }

    public void setResponsableId(Long responsableId) {
        this.responsableId = responsableId;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    public int getPotencialComercial() {
        return potencialComercial;
    }

    public void setPotencialComercial(int potencialComercial) {
        this.potencialComercial = potencialComercial;
    }

    public int getAfinidadPublico() {
        return afinidadPublico;
    }

    public void setAfinidadPublico(int afinidadPublico) {
        this.afinidadPublico = afinidadPublico;
    }

    public EstadoOportunidad getEstado() {
        return estado;
    }

    public void setEstado(EstadoOportunidad estado) {
        this.estado = estado;
    }

    public Long getEventoId() {
        return eventoId;
    }

    public void setEventoId(Long eventoId) {
        this.eventoId = eventoId;
    }

    public Long getOrganizacionId() {
        return organizacionId;
    }

    public void setOrganizacionId(Long organizacionId) {
        this.organizacionId = organizacionId;
    }

    public Long getContactoId() {
        return contactoId;
    }

    public void setContactoId(Long contactoId) {
        this.contactoId = contactoId;
    }

    public String getFechaUltimaActualizacion() {
        return fechaUltimaActualizacion;
    }

    public void setFechaUltimaActualizacion(String fechaUltimaActualizacion) {
        this.fechaUltimaActualizacion = fechaUltimaActualizacion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Long getCreadoPorId() {
        return creadoPorId;
    }

    public void setCreadoPorId(Long creadoPorId) {
        this.creadoPorId = creadoPorId;
    }
}
