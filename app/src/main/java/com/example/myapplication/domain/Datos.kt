package com.example.myapplication.domain

import com.example.myapplication.data.AreaContacto
import com.example.myapplication.data.ContactoEntity
import com.example.myapplication.data.EventoEntity
import com.example.myapplication.data.OrganizacionEntity
import com.example.myapplication.data.EstadoOportunidad
import com.example.myapplication.data.MedioContacto
import com.example.myapplication.data.Prioridad
import com.example.myapplication.data.TipoAccion
import com.example.myapplication.data.TipoOportunidad
import com.example.myapplication.data.TipoOrganizacion

/*
 * Datos de formularios tal como los escribe el usuario (texto).
 * Las reglas de validación están en Validar; los VM convierten estos datos en entidades.
 */

data class DatosOportunidad(
    val nombre: String = "",
    val tipo: TipoOportunidad = TipoOportunidad.OTRA,
    val descripcion: String = "",
    val fuente: String = "",
    val fechaDeteccion: String = Fechas.hoy(),
    val responsableId: Long? = null,
    val prioridad: Prioridad = Prioridad.MEDIA,
    val potencial: String = "3",
    val afinidad: String = "3",
    val eventoId: Long? = null,
    val contactoId: Long? = null,
    val estado: EstadoOportunidad = EstadoOportunidad.EVENTO_IDENTIFICADO,
    val observaciones: String = ""
)

data class DatosEvento(
    val nombre: String = "",
    val tipo: TipoOportunidad = TipoOportunidad.EVENTO_CORPORATIVO,
    val descripcion: String = "",
    val fechaInicio: String = Fechas.hoy(),
    val fechaTermino: String = Fechas.hoy(),
    val horario: String = "",
    val ubicacion: String = "",
    val comuna: String = "",
    val region: String = "",
    val organizacionId: Long? = null,
    val publicoEsperado: String = "",
    val publicoObjetivo: String = "",
    val asistentes: String = "",
    val condiciones: String = "",
    val requisitos: String = "",
    val costo: String = "0",
    val espacios: String = "",
    val observaciones: String = ""
)

data class DatosOrganizacion(
    val nombre: String = "",
    val tipo: TipoOrganizacion = TipoOrganizacion.EMPRESA,
    val rubro: String = "",
    val comuna: String = "",
    val region: String = "",
    val sitioWeb: String = "",
    val publicoAsociado: String = "",
    val observaciones: String = ""
)

data class DatosContacto(
    val nombre: String = "",
    val organizacionId: Long? = null,
    val cargo: String = "",
    val area: AreaContacto = AreaContacto.EVENTOS,
    val correo: String = "",
    val telefono: String = "",
    val medio: MedioContacto = MedioContacto.CORREO,
    val observaciones: String = ""
)

data class DatosSeguimiento(
    val oportunidadId: Long,
    val tipo: TipoAccion = TipoAccion.SEGUIMIENTO,
    val fecha: String = Fechas.hoy(),
    val hora: String = Fechas.horaActual(),
    val resultado: String = "",
    val proximaAccion: String = "",
    val fechaProximoSeguimiento: String = "",
    val observaciones: String = ""
)

data class DatosPropuesta(
    val oportunidadId: Long,
    val fechaEnvio: String = Fechas.hoy(),
    val descripcion: String = "",
    val condiciones: String = "",
    val costo: String = "0"
)

data class DatosResultado(
    val oportunidadId: Long,
    val fechaRealizacion: String = Fechas.hoy(),
    val estadoFinal: String = "",
    val asistentes: String = "0",
    val contactos: String = "0",
    val interesadas: String = "0",
    val inscripciones: String = "0",
    val observaciones: String = "",
    val evaluacion: String = "",
    val aprendizajes: String = "",
    /** Si es true, al guardar el resultado la oportunidad pasa a "Activación realizada" (cerrada). */
    val cerrar: Boolean = false
)

/** Condiciones de participación que se coordinan con el organizador (módulo de activaciones). */
data class DatosCondiciones(
    val eventoId: Long,
    val fechaInicio: String = Fechas.hoy(),
    val fechaTermino: String = Fechas.hoy(),
    val espacios: String = "",
    val costo: String = "0",
    val requisitos: String = "",
    val condiciones: String = ""
)

// ---------- Conversión de una entidad guardada a los datos del formulario (para editar) ----------

fun EventoEntity.aDatos() = DatosEvento(
    nombre = nombre, tipo = tipo, descripcion = descripcion, fechaInicio = fechaInicio,
    fechaTermino = fechaTermino, horario = horario, ubicacion = ubicacion, comuna = comuna,
    region = region, organizacionId = organizacionId, publicoEsperado = publicoEsperado,
    publicoObjetivo = publicoObjetivo, asistentes = cantidadAsistentes.toString(),
    condiciones = condicionesParticipacion, requisitos = requisitos, costo = costoReferencial.toString(),
    espacios = espaciosDisponibles.toString(), observaciones = observaciones
)

fun OrganizacionEntity.aDatos() = DatosOrganizacion(
    nombre = nombre, tipo = tipo, rubro = rubro, comuna = comuna, region = region,
    sitioWeb = sitioWeb, publicoAsociado = publicoAsociado, observaciones = observaciones
)

fun ContactoEntity.aDatos() = DatosContacto(
    nombre = nombre, organizacionId = organizacionId, cargo = cargo, area = area, correo = correo,
    telefono = telefono, medio = medioPreferido, observaciones = observaciones
)
