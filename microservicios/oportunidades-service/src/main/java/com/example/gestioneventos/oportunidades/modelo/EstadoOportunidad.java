package com.example.gestioneventos.oportunidades.modelo;

public enum EstadoOportunidad {
    EVENTO_IDENTIFICADO("Evento identificado"),
    CONTACTO_PENDIENTE("Contacto pendiente"),
    CONTACTO_REALIZADO("Contacto realizado"),
    PROPUESTA_ENVIADA("Propuesta enviada"),
    EN_ESPERA_RESPUESTA("En espera de respuesta"),
    PARTICIPACION_CONFIRMADA("Participación confirmada"),
    DESCARTADA("Oportunidad descartada"),
    EN_EVALUACION("En evaluación"),
    INFORMACION_INCOMPLETA("Información incompleta"),
    REQUIERE_SEGUIMIENTO("Requiere seguimiento"),
    ACTIVACION_REALIZADA("Activación realizada"),
    ACTIVACION_CANCELADA("Activación cancelada"),
    OPORTUNIDAD_CERRADA("Oportunidad cerrada");

    private final String etiqueta;

    EstadoOportunidad(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
