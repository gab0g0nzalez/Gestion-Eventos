package com.example.myapplication.domain

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldMatch

class FechasSeguridadTest : StringSpec({

    "hoy entrega una fecha ISO" { Fechas.hoy() shouldMatch Regex("""\d{4}-\d{2}-\d{2}""") }

    "ahora entrega fecha y hora" { Fechas.ahora() shouldMatch Regex("""\d{4}-\d{2}-\d{2} \d{2}:\d{2}""") }

    "horaActual entrega HH:MM" { Fechas.horaActual() shouldMatch Regex("""\d{2}:\d{2}""") }

    "sumarDias avanza y retrocede el calendario" {
        Fechas.sumarDias("2026-11-12", 14) shouldBe "2026-11-26"
        Fechas.sumarDias("2026-12-25", 10) shouldBe "2027-01-04"
        Fechas.sumarDias("2026-11-12", -12) shouldBe "2026-10-31"
    }

    "sumarDias con una fecha inválida parte desde hoy" {
        Fechas.sumarDias("basura", 0) shouldBe Fechas.hoy()
    }

    "esValida acepta fechas reales y rechaza las imposibles" {
        Fechas.esValida("2026-11-12") shouldBe true
        Fechas.esValida("2028-02-29") shouldBe true
        Fechas.esValida("2026-02-30") shouldBe false
        Fechas.esValida("2026-13-01") shouldBe false
        Fechas.esValida("12-11-2026") shouldBe false
        Fechas.esValida("") shouldBe false
    }

    "esHoraValida exige HH:MM de 00:00 a 23:59" {
        Fechas.esHoraValida("09:30") shouldBe true
        Fechas.esHoraValida("23:59") shouldBe true
        Fechas.esHoraValida("24:00") shouldBe false
        Fechas.esHoraValida("9:30") shouldBe false
        Fechas.esHoraValida("10:60") shouldBe false
    }

    "hash entrega SHA-256 en hexadecimal" {
        Seguridad.hash("123456") shouldBe "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92"
    }

    "hash es determinista y distingue textos" {
        Seguridad.hash("a") shouldBe Seguridad.hash("a")
        (Seguridad.hash("a") == Seguridad.hash("b")) shouldBe false
    }
})
