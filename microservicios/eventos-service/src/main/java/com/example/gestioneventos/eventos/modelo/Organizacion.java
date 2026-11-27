package com.example.gestioneventos.eventos.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "organizaciones")
public class Organizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Campo obligatorio")
    private String nombre;

    @NotNull(message = "Campo obligatorio")
    @Enumerated(EnumType.STRING)
    private TipoOrganizacion tipo;

    @NotBlank(message = "Campo obligatorio")
    private String rubro;

    @NotBlank(message = "Campo obligatorio")
    private String comuna;

    @NotBlank(message = "Campo obligatorio")
    private String region;

    private String sitioWeb;

    private String publicoAsociado;

    @Column(length = 1000)
    private String observaciones;

    public Organizacion() {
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

    public TipoOrganizacion getTipo() {
        return tipo;
    }

    public void setTipo(TipoOrganizacion tipo) {
        this.tipo = tipo;
    }

    public String getRubro() {
        return rubro;
    }

    public void setRubro(String rubro) {
        this.rubro = rubro;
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

    public String getSitioWeb() {
        return sitioWeb;
    }

    public void setSitioWeb(String sitioWeb) {
        this.sitioWeb = sitioWeb;
    }

    public String getPublicoAsociado() {
        return publicoAsociado;
    }

    public void setPublicoAsociado(String publicoAsociado) {
        this.publicoAsociado = publicoAsociado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
