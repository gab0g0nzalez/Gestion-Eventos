package com.example.gestioneventos.eventos.modelo;

public enum MedioContacto {
    CORREO("Correo"),
    TELEFONO("Teléfono"),
    PRESENCIAL("Presencial"),
    REDES_SOCIALES("Redes sociales");

    private final String etiqueta;

    MedioContacto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
