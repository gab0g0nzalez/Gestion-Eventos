package com.example.myapplication

import com.example.myapplication.data.*

/** Constructores de entidades de prueba compartidos por todas las pruebas unitarias. */

fun usuario(id: Long = 1L, nombre: String = "Ejecutivo Demo", correo: String = "comercial@ejemplo.com") = UsuarioEntity(
    id = id, nombre = nombre, correo = correo, claveHash = "", perfil = Perfil.COMERCIAL, area = "Ventas",
    zona = "RM", activo = true, fechaCreacion = "2026-11-01 10:00", fechaActualizacion = "2026-11-01 10:00"
)

fun evento(id: Long = 1L, nombre: String = "Feria", fechaInicio: String = "2026-11-20", organizacionId: Long? = 1L) = EventoEntity(
    id = id, nombre = nombre, tipo = TipoOportunidad.EVENTO_CORPORATIVO, descripcion = "", fechaInicio = fechaInicio,
    fechaTermino = fechaInicio, horario = "09:00-18:00", ubicacion = "Centro", comuna = "Santiago", region = "RM",
    organizacionId = organizacionId, publicoEsperado = "", publicoObjetivo = "", cantidadAsistentes = 100,
    condicionesParticipacion = "", requisitos = "", costoReferencial = 0L, espaciosDisponibles = 5, observaciones = ""
)

fun organizacion(id: Long = 1L, nombre: String = "Org Demo") = OrganizacionEntity(
    id = id, nombre = nombre, tipo = TipoOrganizacion.EMPRESA, rubro = "Servicios", comuna = "Santiago",
    region = "RM", sitioWeb = "", publicoAsociado = "", observaciones = ""
)

fun contacto(id: Long = 1L, nombre: String = "Contacto Demo", ultimo: String? = null) = ContactoEntity(
    id = id, nombre = nombre, organizacionId = 1L, cargo = "Coordinador", area = AreaContacto.EVENTOS,
    correo = "c@ejemplo.com", telefono = "", medioPreferido = MedioContacto.CORREO,
    fechaUltimoContacto = ultimo, observaciones = ""
)

fun oportunidad(
    id: Long = 1L,
    nombre: String = "Stand",
    estado: EstadoOportunidad = EstadoOportunidad.EVENTO_IDENTIFICADO,
    creadoPor: Long? = 1L
) = OportunidadEntity(
    id = id, nombre = nombre, tipo = TipoOportunidad.FERIA_EMPRESARIAL, descripcion = "", fuenteInformacion = "",
    fechaDeteccion = "2026-11-01", responsableId = 1L, prioridad = Prioridad.MEDIA, potencialComercial = 3,
    afinidadPublico = 3, estado = estado, eventoId = 1L, organizacionId = 1L, contactoId = 1L,
    fechaUltimaActualizacion = "2026-11-01 10:00", observaciones = "", creadoPorId = creadoPor
)

fun seguimiento(oportunidadId: Long = 1L, fecha: String = "2026-11-02", hora: String = "10:00", proximo: String? = null) =
    SeguimientoEntity(
        id = 1L, oportunidadId = oportunidadId, tipoAccion = TipoAccion.LLAMADA, fecha = fecha, hora = hora,
        resultado = "ok", proximaAccion = "", fechaProximoSeguimiento = proximo, observaciones = "", usuarioId = 1L
    )

fun propuesta(id: Long = 1L, oportunidadId: Long = 1L, respondida: Boolean = false) = PropuestaEntity(
    id = id, oportunidadId = oportunidadId, fechaEnvio = "2026-11-03", descripcion = "Stand",
    condicionesParticipacion = "", costoReferencial = 1000L, respondida = respondida
)

fun resumen(
    id: Long = 1L,
    nombre: String = "Stand",
    estado: EstadoOportunidad = EstadoOportunidad.EVENTO_IDENTIFICADO,
    prioridad: Prioridad = Prioridad.MEDIA,
    organizacion: String? = "Org Demo",
    comuna: String? = "Santiago",
    responsableId: Long? = 1L,
    deteccion: String = "2026-11-05"
) = OportunidadResumen(
    id = id, nombre = nombre, tipo = TipoOportunidad.FERIA_EMPRESARIAL, estado = estado, prioridad = prioridad,
    fechaDeteccion = deteccion, responsableId = responsableId, responsableNombre = "Ejecutivo", eventoNombre = "Feria",
    eventoFecha = "2026-11-20", eventoComuna = comuna, eventoRegion = "RM", organizacionNombre = organizacion,
    fechaUltimaActualizacion = "2026-11-05 10:00"
)
