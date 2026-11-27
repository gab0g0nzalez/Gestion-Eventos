package com.example.gestioneventos.oportunidades.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "seguimientos")
public class Seguimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long oportunidadId;

    @NotNull(message = "Campo obligatorio")
    @Enumerated(EnumType.STRING)
    private TipoAccion tipoAccion;

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Use formato AAAA-MM-DD")
    private String fecha;

    @NotBlank(message = "Campo obligatorio")
    private String hora;

    @NotBlank(message = "Campo obligatorio")
    @Column(length = 1000)
    private String resultado;

    @Column(length = 500)
    private String proximaAccion;

    private String fechaProximoSeguimiento;

    @Column(length = 1000)
    private String observaciones;

    private Long usuarioId;

    public Seguimiento() {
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

    public TipoAccion getTipoAccion() {
        return tipoAccion;
    }

    public void setTipoAccion(TipoAccion tipoAccion) {
        this.tipoAccion = tipoAccion;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public String getProximaAccion() {
        return proximaAccion;
    }

    public void setProximaAccion(String proximaAccion) {
        this.proximaAccion = proximaAccion;
    }

    public String getFechaProximoSeguimiento() {
        return fechaProximoSeguimiento;
    }

    public void setFechaProximoSeguimiento(String fechaProximoSeguimiento) {
        this.fechaProximoSeguimiento = fechaProximoSeguimiento;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }
}
