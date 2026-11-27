package com.example.myapplication.domain

import com.example.myapplication.data.EstadoOportunidad
import com.example.myapplication.data.Perfil
import com.example.myapplication.data.Prioridad
import com.example.myapplication.data.TipoOportunidad
import com.example.myapplication.evento
import com.example.myapplication.oportunidad
import com.example.myapplication.propuesta
import com.example.myapplication.resumen
import com.example.myapplication.seguimiento
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

class ReglasNegocioTest : StringSpec({

    val hoy = "2026-11-12"

    // ---------- Alertas ----------
    "un evento dentro de los próximos 14 días genera alerta de evento próximo" {
        val alertas = Alertas.calcular(hoy, emptyList(), listOf(evento(1, "Cerca", "2026-11-20")), emptyList(), emptyList())
        alertas.map { it.tipo } shouldContainExactly listOf(TipoAlerta.EVENTO_PROXIMO)
        alertas.first().detalle shouldBe "Inicia el 2026-11-20 en Santiago"
    }

    "eventos pasados o muy lejanos no generan alerta" {
        val eventos = listOf(evento(1, "Pasado", "2026-11-11"), evento(2, "Lejano", "2026-11-27"))
        Alertas.calcular(hoy, emptyList(), eventos, emptyList(), emptyList()).shouldBeEmpty()
    }

    "los límites del rango (hoy y hoy + 14) sí generan alerta" {
        val eventos = listOf(evento(1, "Hoy", hoy), evento(2, "Límite", "2026-11-26"))
        Alertas.calcular(hoy, emptyList(), eventos, emptyList(), emptyList()).size shouldBe 2
    }

    "un seguimiento vencido en una oportunidad abierta genera alerta de atraso" {
        val op = oportunidad(1, estado = EstadoOportunidad.CONTACTO_REALIZADO)
        val alertas = Alertas.calcular(hoy, listOf(op), emptyList(), listOf(seguimiento(1, proximo = "2026-11-05")), emptyList())
        alertas.map { it.tipo } shouldContainExactly listOf(TipoAlerta.SEGUIMIENTO_ATRASADO)
        alertas.first().oportunidadId shouldBe 1L
    }

    "solo se evalúa el último seguimiento de cada oportunidad" {
        val op = oportunidad(1, estado = EstadoOportunidad.CONTACTO_REALIZADO)
        val viejo = seguimiento(1, fecha = "2026-11-01", hora = "09:00", proximo = "2026-11-03")
        val nuevo = seguimiento(1, fecha = "2026-11-10", hora = "09:00", proximo = "2026-11-20")
        Alertas.calcular(hoy, listOf(op), emptyList(), listOf(viejo, nuevo), emptyList()).shouldBeEmpty()
    }

    "una oportunidad cerrada no genera alertas de gestión" {
        val op = oportunidad(1, estado = EstadoOportunidad.DESCARTADA)
        Alertas.calcular(hoy, listOf(op), emptyList(), listOf(seguimiento(1, proximo = "2026-11-05")), emptyList()).shouldBeEmpty()
    }

    "una oportunidad identificada o con contacto pendiente genera alerta de sin contacto" {
        val ops = listOf(
            oportunidad(1, estado = EstadoOportunidad.EVENTO_IDENTIFICADO),
            oportunidad(2, estado = EstadoOportunidad.CONTACTO_PENDIENTE),
            oportunidad(3, estado = EstadoOportunidad.CONTACTO_REALIZADO)
        )
        val alertas = Alertas.calcular(hoy, ops, emptyList(), emptyList(), emptyList())
        alertas.map { it.tipo }.distinct() shouldContainExactly listOf(TipoAlerta.OPORTUNIDAD_SIN_CONTACTO)
        alertas.size shouldBe 2
    }

    "una propuesta sin respuesta genera alerta con el nombre de la oportunidad" {
        val op = oportunidad(1, "Stand grande", EstadoOportunidad.PROPUESTA_ENVIADA)
        val alertas = Alertas.calcular(hoy, listOf(op), emptyList(), emptyList(), listOf(propuesta(oportunidadId = 1)))
        alertas.single().titulo shouldBe "Stand grande"
        alertas.single().tipo shouldBe TipoAlerta.PROPUESTA_SIN_RESPUESTA
    }

    "una propuesta huérfana usa su número como título y una respondida no alerta" {
        val alertas = Alertas.calcular(hoy, emptyList(), emptyList(), emptyList(), listOf(propuesta(id = 9, oportunidadId = 77), propuesta(id = 10, respondida = true)))
        alertas.single().titulo shouldBe "Propuesta #9"
    }

    "las etiquetas de alerta están definidas" {
        TipoAlerta.entries.forEach { it.etiqueta.isNotBlank() shouldBe true }
    }

    // ---------- Indicadores ----------
    "los indicadores cuentan por estado" {
        val ops = listOf(
            oportunidad(1, estado = EstadoOportunidad.PARTICIPACION_CONFIRMADA),
            oportunidad(2, estado = EstadoOportunidad.PROPUESTA_ENVIADA),
            oportunidad(3, estado = EstadoOportunidad.EN_ESPERA_RESPUESTA),
            oportunidad(4, estado = EstadoOportunidad.DESCARTADA),
            oportunidad(5, estado = EstadoOportunidad.ACTIVACION_REALIZADA)
        )
        val r = Indicadores.calcular(ops)
        r.total shouldBe 5
        r.activas shouldBe 3
        r.confirmadas shouldBe 1
        r.propuestasEnviadas shouldBe 2
        r.descartadas shouldBe 1
        r.porEstado[EstadoOportunidad.DESCARTADA] shouldBe 1
    }

    "sin oportunidades los indicadores quedan en cero" {
        Indicadores.calcular(emptyList()) shouldBe ResumenIndicadores()
    }

    // ---------- Filtros ----------
    val lista = listOf(
        resumen(1, "Feria dental", EstadoOportunidad.CONTACTO_REALIZADO, Prioridad.ALTA, "Clínica Norte", "Puente Alto", 1, "2026-11-01"),
        resumen(2, "Jornada municipal", EstadoOportunidad.PROPUESTA_ENVIADA, Prioridad.BAJA, "Municipalidad", "Maipú", 2, "2026-11-10"),
        resumen(3, "Sin organización", organizacion = null, comuna = null, responsableId = null)
    )

    "sin filtros se devuelve toda la lista" { Filtros.aplicar(lista, FiltroOportunidades()).size shouldBe 3 }

    "el texto busca en nombre y organización sin distinguir mayúsculas" {
        Filtros.aplicar(lista, FiltroOportunidades(texto = "DENTAL")).map { it.id } shouldContainExactly listOf(1L)
        Filtros.aplicar(lista, FiltroOportunidades(texto = "municipalidad")).map { it.id } shouldContainExactly listOf(2L)
    }

    "filtra por estado, prioridad, tipo y responsable" {
        Filtros.aplicar(lista, FiltroOportunidades(estado = EstadoOportunidad.PROPUESTA_ENVIADA)).map { it.id } shouldContainExactly listOf(2L)
        Filtros.aplicar(lista, FiltroOportunidades(prioridad = Prioridad.ALTA)).map { it.id } shouldContainExactly listOf(1L)
        Filtros.aplicar(lista, FiltroOportunidades(tipo = TipoOportunidad.FERIA_EMPRESARIAL)).size shouldBe 3
        Filtros.aplicar(lista, FiltroOportunidades(tipo = TipoOportunidad.PATROCINIO)).shouldBeEmpty()
        Filtros.aplicar(lista, FiltroOportunidades(responsableId = 2L)).map { it.id } shouldContainExactly listOf(2L)
    }

    "la comuna se busca en comuna o región" {
        Filtros.aplicar(lista, FiltroOportunidades(comuna = "maipú")).map { it.id } shouldContainExactly listOf(2L)
        Filtros.aplicar(lista, FiltroOportunidades(comuna = "RM")).size shouldBe 3
    }

    "filtra por rango de fecha de detección" {
        Filtros.aplicar(lista, FiltroOportunidades(desde = "2026-11-06")).map { it.id } shouldContainExactly listOf(2L)
        Filtros.aplicar(lista, FiltroOportunidades(hasta = "2026-11-02")).map { it.id } shouldContainExactly listOf(1L)
    }

    // ---------- Permisos por perfil ----------
    "el ejecutivo registra y gestiona, pero no supervisa" {
        Permisos.puedeRegistrar(Perfil.COMERCIAL) shouldBe true
        Permisos.puedeGestionar(Perfil.COMERCIAL) shouldBe true
        Permisos.puedeSupervisar(Perfil.COMERCIAL) shouldBe false
    }

    "el supervisor registra, gestiona y supervisa" {
        Permisos.puedeRegistrar(Perfil.SUPERVISOR) shouldBe true
        Permisos.puedeSupervisar(Perfil.SUPERVISOR) shouldBe true
    }

    "marketing solo consulta y usa el módulo de activaciones" {
        Permisos.puedeRegistrar(Perfil.MARKETING) shouldBe false
        Permisos.puedeGestionar(Perfil.MARKETING) shouldBe false
        Permisos.puedeSupervisar(Perfil.MARKETING) shouldBe false
    }

    "las activaciones son un módulo disponible para cualquier perfil con sesión" {
        Perfil.entries.forEach { Permisos.puedeUsarActivaciones(it) shouldBe true }
        Permisos.puedeUsarActivaciones(null) shouldBe false
        Permisos.puedeRegistrar(null) shouldBe false
    }

    // ---------- Supervisión ----------
    "la supervisión cuenta la carga por responsable y lo que no tiene responsable" {
        val lista = listOf(
            resumen(1, responsableId = 1, prioridad = Prioridad.ALTA),
            resumen(2, responsableId = 1, estado = EstadoOportunidad.DESCARTADA, prioridad = Prioridad.ALTA),
            resumen(3, responsableId = 2),
            resumen(4, responsableId = null, prioridad = Prioridad.ALTA)
        )
        val r = Supervision.calcular(lista)
        r.sinResponsable shouldBe 1
        r.altaPrioridadActivas shouldBe 2
        val ejecutivo = r.porResponsable.first { it.nombre == "Ejecutivo" }
        ejecutivo.total shouldBe 3
        ejecutivo.activas shouldBe 2
        ejecutivo.altaPrioridad shouldBe 1
    }

    "sin oportunidades la supervisión queda vacía" {
        Supervision.calcular(emptyList()) shouldBe ResumenSupervision()
    }

    // ---------- Activaciones ----------
    "el módulo separa las activaciones por coordinar de las realizadas" {
        val lista = listOf(
            resumen(1, estado = EstadoOportunidad.PROPUESTA_ENVIADA),
            resumen(2, estado = EstadoOportunidad.EN_ESPERA_RESPUESTA),
            resumen(3, estado = EstadoOportunidad.PARTICIPACION_CONFIRMADA),
            resumen(4, estado = EstadoOportunidad.ACTIVACION_REALIZADA),
            resumen(5, estado = EstadoOportunidad.EVENTO_IDENTIFICADO),
            resumen(6, estado = EstadoOportunidad.DESCARTADA)
        )
        Activaciones.porCoordinar(lista).map { it.id } shouldContainExactly listOf(1L, 2L, 3L)
        Activaciones.realizadas(lista).map { it.id } shouldContainExactly listOf(4L)
    }
})
