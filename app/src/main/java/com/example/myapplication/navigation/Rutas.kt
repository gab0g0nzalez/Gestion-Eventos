package com.example.myapplication.navigation

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RESUMEN = "resumen"
    const val INICIO = "inicio"
    const val OPORTUNIDADES = "oportunidades"
    const val OPORTUNIDAD = "oportunidad/{id}"
    const val FORMULARIO_OPORTUNIDAD = "oportunidad_form/{id}"
    const val EVENTOS = "eventos"
    const val EVENTO_FORM = "evento_form/{id}"
    const val ORGANIZACIONES = "organizaciones"
    const val ORGANIZACION_FORM = "organizacion_form/{id}"
    const val CONTACTOS = "contactos"
    const val CONTACTO_FORM = "contacto_form/{id}"
    const val ALERTAS = "alertas"
    const val PERFIL = "perfil"

    const val ACTIVACIONES = "activaciones"

    const val QR = "qr"

    /** Posts de la API externa (JSONPlaceholder). */
    const val NOVEDADES = "novedades"

    /** Catálogo de eventos externos (API REST opcional del caso). */
    const val EVENTOS_EXTERNOS = "eventos_externos"

    /** Id 0 significa "nueva oportunidad". */
    fun oportunidad(id: Long) = "oportunidad/$id"
    fun formularioOportunidad(id: Long) = "oportunidad_form/$id"

    /** En los formularios de catálogo, id 0 significa "nuevo" y otro valor edita el registro. */
    fun formularioEvento(id: Long) = "evento_form/$id"
    fun formularioOrganizacion(id: Long) = "organizacion_form/$id"
    fun formularioContacto(id: Long) = "contacto_form/$id"
}
