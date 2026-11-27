package com.example.myapplication.domain

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.maps.shouldNotContainKey
import io.kotest.matchers.shouldBe

class ValidarTest : StringSpec({

    // ---------- correo y registro ----------
    "un correo sin arroba o sin dominio no es válido" {
        Validar.correoValido("contacto.ejemplo.cl") shouldBe false
        Validar.correoValido("contacto@ejemplo") shouldBe false
        Validar.correoValido("contacto@ejemplo.cl") shouldBe true
        Validar.correoValido("  contacto@ejemplo.cl  ") shouldBe true
    }

    "un registro completo no tiene errores" {
        Validar.registro("Ana", "ana@ejemplo.com", "secreta", "Ventas", "RM", true) shouldBe emptyMap()
    }

    "un registro vacío reporta todos los campos" {
        val e = Validar.registro("", "x", "123", "", "", false)
        listOf("nombre", "correo", "clave", "area", "zona", "terminos").forEach { e.shouldContainKey(it) }
    }

    // ---------- oportunidad ----------
    "una oportunidad sin nombre reporta error en nombre" {
        Validar.oportunidad(DatosOportunidad(eventoId = 1L)).shouldContainKey("nombre")
    }

    "una oportunidad sin evento asociado reporta error en evento" {
        Validar.oportunidad(DatosOportunidad(nombre = "Feria")).shouldContainKey("evento")
    }

    "una oportunidad con datos completos no tiene errores" {
        Validar.oportunidad(DatosOportunidad(nombre = "Feria", eventoId = 1L)) shouldBe emptyMap()
    }

    "potencial y afinidad deben estar entre 1 y 5" {
        val e = Validar.oportunidad(DatosOportunidad(nombre = "Feria", eventoId = 1L, potencial = "7", afinidad = "0"))
        e.shouldContainKey("potencial")
        e.shouldContainKey("afinidad")
        Validar.oportunidad(DatosOportunidad(nombre = "F", eventoId = 1L, potencial = "x")).shouldContainKey("potencial")
    }

    "la fecha de detección debe ser válida" {
        Validar.oportunidad(DatosOportunidad(nombre = "F", eventoId = 1L, fechaDeteccion = "ayer"))
            .shouldContainKey("fechaDeteccion")
    }

    // ---------- evento ----------
    fun eventoValido() = DatosEvento(
        nombre = "Congreso", horario = "09:00-18:00", ubicacion = "Centro", comuna = "Santiago", region = "RM",
        organizacionId = 1L, asistentes = "100", espacios = "5", fechaInicio = "2026-11-10", fechaTermino = "2026-11-10"
    )

    "un evento completo no tiene errores" { Validar.evento(eventoValido()) shouldBe emptyMap() }

    "un evento cuyo término es anterior al inicio reporta error en fechaTermino" {
        Validar.evento(eventoValido().copy(fechaTermino = "2026-11-09")).shouldContainKey("fechaTermino")
    }

    "las fechas de un evento deben tener formato válido" {
        val e = Validar.evento(eventoValido().copy(fechaInicio = "x", fechaTermino = "y"))
        e.shouldContainKey("fechaInicio")
        e.shouldContainKey("fechaTermino")
    }

    "el horario de un evento debe tener formato HH:MM-HH:MM" {
        Validar.evento(eventoValido().copy(horario = "9am")).shouldContainKey("horario")
        Validar.evento(eventoValido().copy(horario = "09:00 - 18:00")).shouldNotContainKey("horario")
    }

    "un evento exige textos, organización y números válidos" {
        val e = Validar.evento(DatosEvento(asistentes = "-1", costo = "abc", espacios = "x"))
        listOf("nombre", "ubicacion", "comuna", "region", "organizacion", "asistentes", "costo", "espacios", "horario")
            .forEach { e.shouldContainKey(it) }
    }

    // ---------- organización y contacto ----------
    "una organización exige nombre, rubro, comuna y región" {
        val e = Validar.organizacion(DatosOrganizacion())
        listOf("nombre", "rubro", "comuna", "region").forEach { e.shouldContainKey(it) }
        Validar.organizacion(DatosOrganizacion("Org", rubro = "R", comuna = "C", region = "RM")) shouldBe emptyMap()
    }

    "un contacto exige nombre, organización, cargo y un medio de contacto" {
        val e = Validar.contacto(DatosContacto())
        listOf("nombre", "organizacion", "cargo", "medio").forEach { e.shouldContainKey(it) }
    }

    "un contacto con teléfono pero sin correo es válido; un correo mal escrito no" {
        val base = DatosContacto(nombre = "A", organizacionId = 1L, cargo = "Jefe", telefono = "+56 9 0000 0000")
        Validar.contacto(base) shouldBe emptyMap()
        Validar.contacto(base.copy(correo = "malo")).shouldContainKey("correo")
    }

    // ---------- seguimiento, propuesta y resultado ----------
    "un seguimiento válido no tiene errores" {
        Validar.seguimiento(DatosSeguimiento(1L, resultado = "ok", fecha = "2026-11-02", hora = "10:00")) shouldBe emptyMap()
    }

    "un seguimiento exige fecha, hora y resultado" {
        val e = Validar.seguimiento(DatosSeguimiento(1L, fecha = "x", hora = "99:99", resultado = ""))
        listOf("fecha", "hora", "resultado").forEach { e.shouldContainKey(it) }
    }

    "el próximo seguimiento debe ser válido y no anterior" {
        val base = DatosSeguimiento(1L, resultado = "ok", fecha = "2026-11-10", hora = "10:00")
        Validar.seguimiento(base.copy(fechaProximoSeguimiento = "mañana")).shouldContainKey("fechaProximoSeguimiento")
        Validar.seguimiento(base.copy(fechaProximoSeguimiento = "2026-11-09")).shouldContainKey("fechaProximoSeguimiento")
        Validar.seguimiento(base.copy(fechaProximoSeguimiento = "2026-11-11")) shouldBe emptyMap()
    }

    "una propuesta exige fecha, descripción y costo numérico" {
        val e = Validar.propuesta(DatosPropuesta(1L, fechaEnvio = "x", descripcion = "", costo = "-5"))
        listOf("fechaEnvio", "descripcion", "costo").forEach { e.shouldContainKey(it) }
        Validar.propuesta(DatosPropuesta(1L, descripcion = "Stand", costo = "1000")) shouldBe emptyMap()
    }

    "un resultado exige fecha, estado final y cifras válidas" {
        val e = Validar.resultado(
            DatosResultado(1L, fechaRealizacion = "x", estadoFinal = "", asistentes = "a", contactos = "-1", interesadas = "z", inscripciones = "9999999")
        )
        listOf("fechaRealizacion", "estadoFinal", "asistentes", "contactos", "interesadas", "inscripciones")
            .forEach { e.shouldContainKey(it) }
        Validar.resultado(DatosResultado(1L, estadoFinal = "Realizada")) shouldBe emptyMap()
    }

    // ---------- conversión entidad -> formulario ----------
    "editar un evento rellena el formulario con sus datos" {
        val d = com.example.myapplication.evento(id = 4L, nombre = "Congreso").aDatos()
        d.nombre shouldBe "Congreso"
        d.asistentes shouldBe "100"
        d.espacios shouldBe "5"
        d.costo shouldBe "0"
        d.organizacionId shouldBe 1L
    }

    "editar una organización o un contacto rellena el formulario" {
        com.example.myapplication.organizacion(nombre = "Org X").aDatos().nombre shouldBe "Org X"
        val c = com.example.myapplication.contacto(nombre = "Ana").aDatos()
        c.nombre shouldBe "Ana"
        c.correo shouldBe "c@ejemplo.com"
    }

    "las condiciones de participación válidas no tienen errores" {
        Validar.condiciones(DatosCondiciones(1L, "2026-12-01", "2026-12-02", espacios = "5", costo = "1000")) shouldBe emptyMap()
    }

    "las condiciones validan fechas, espacios y costo" {
        val e = Validar.condiciones(DatosCondiciones(1L, "x", "y", espacios = "-1", costo = "abc"))
        listOf("fechaInicio", "fechaTermino", "espacios", "costo").forEach { e.shouldContainKey(it) }
        Validar.condiciones(DatosCondiciones(1L, "2026-12-05", "2026-12-01", espacios = "1")).shouldContainKey("fechaTermino")
    }
})
