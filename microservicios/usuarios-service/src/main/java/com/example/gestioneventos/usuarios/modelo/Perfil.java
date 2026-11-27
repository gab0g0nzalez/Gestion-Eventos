package com.example.gestioneventos.usuarios.modelo;

public enum Perfil {
    COMERCIAL("Ejecutivo comercial"),
    SUPERVISOR("Supervisor o responsable"),
    MARKETING("Marketing o comunicaciones");

    private final String etiqueta;

    Perfil(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
