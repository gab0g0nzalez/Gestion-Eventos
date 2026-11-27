package com.example.gestioneventos.eventos.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "contactos")
public class Contacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Campo obligatorio")
    private String nombre;

    @NotNull(message = "Campo obligatorio")
    private Long organizacionId;

    @NotBlank(message = "Campo obligatorio")
    private String cargo;

    @NotNull(message = "Campo obligatorio")
    @Enumerated(EnumType.STRING)
    private AreaContacto area;

    private String correo;

    private String telefono;

    @NotNull(message = "Campo obligatorio")
    @Enumerated(EnumType.STRING)
    private MedioContacto medioPreferido;

    private String fechaUltimoContacto;

    @Column(length = 1000)
    private String observaciones;

    public Contacto() {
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

    public Long getOrganizacionId() {
        return organizacionId;
    }

    public void setOrganizacionId(Long organizacionId) {
        this.organizacionId = organizacionId;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public AreaContacto getArea() {
        return area;
    }

    public void setArea(AreaContacto area) {
        this.area = area;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public MedioContacto getMedioPreferido() {
        return medioPreferido;
    }

    public void setMedioPreferido(MedioContacto medioPreferido) {
        this.medioPreferido = medioPreferido;
    }

    public String getFechaUltimoContacto() {
        return fechaUltimoContacto;
    }

    public void setFechaUltimoContacto(String fechaUltimoContacto) {
        this.fechaUltimoContacto = fechaUltimoContacto;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
