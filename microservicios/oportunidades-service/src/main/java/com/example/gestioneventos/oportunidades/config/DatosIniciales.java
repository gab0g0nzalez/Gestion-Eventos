package com.example.gestioneventos.oportunidades.config;

import com.example.gestioneventos.comun.Fechas;
import com.example.gestioneventos.oportunidades.modelo.*;
import com.example.gestioneventos.oportunidades.repositorio.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seis oportunidades ficticias con seguimientos, propuestas e historial. Referencian usuarios (1..3),
 * organizaciones (1..4), contactos (1..4) y eventos (1..5) que cargan los otros servicios con bases nuevas.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final OportunidadRepository oportunidades;
    private final SeguimientoRepository seguimientos;
    private final PropuestaRepository propuestas;
    private final HistorialRepository historial;

    public DatosIniciales(OportunidadRepository oportunidades, SeguimientoRepository seguimientos,
                          PropuestaRepository propuestas, HistorialRepository historial) {
        this.oportunidades = oportunidades;
        this.seguimientos = seguimientos;
        this.propuestas = propuestas;
        this.historial = historial;
    }

    private static String d(int dias) {
        return Fechas.sumarDias(Fechas.hoy(), dias);
    }

    @Override
    public void run(String... args) {
        if (oportunidades.count() > 0) {
            return;
        }
        final long comercial = 1L;
        final long supervisor = 2L;

        Long o1 = op("Stand de convenios en feria de beneficios", TipoOportunidad.FERIA_EMPRESARIAL,
                "Evaluar stand para ofrecer convenio dental", "Sitio web ficticio", d(-12), comercial, Prioridad.ALTA,
                4, 4, EstadoOportunidad.CONTACTO_REALIZADO, 1L, 1L, 1L, "Interés inicial", comercial);
        Long o2 = op("Participación en jornada municipal", TipoOportunidad.ACTIVIDAD_MUNICIPAL,
                "Presentar propuesta de participación", "Redes sociales ficticias", d(-15), comercial, Prioridad.MEDIA,
                3, 5, EstadoOportunidad.PROPUESTA_ENVIADA, 2L, 2L, 2L, "", comercial);
        Long o3 = op("Actividad de bienestar para trabajadores", TipoOportunidad.ACTIVIDAD_TRABAJADORES,
                "Detectada con poca anticipación", "Referencia ficticia", d(-2), null, Prioridad.ALTA,
                5, 3, EstadoOportunidad.EVENTO_IDENTIFICADO, 3L, 3L, 3L, "Sin responsable asignado", comercial);
        Long o4 = op("Feria institucional en Concepción", TipoOportunidad.FERIA_INSTITUCIONAL,
                "Participación confirmada en feria", "Correo ficticio", d(-20), supervisor, Prioridad.MEDIA,
                4, 4, EstadoOportunidad.PARTICIPACION_CONFIRMADA, 4L, 4L, 4L, "", supervisor);
        Long o5 = op("Evento corporativo finalizado", TipoOportunidad.EVENTO_CORPORATIVO,
                "Oportunidad cerrada por fecha", "Contacto directo ficticio", d(-30), null, Prioridad.BAJA,
                2, 2, EstadoOportunidad.DESCARTADA, 5L, 3L, 3L, "Descartada", comercial);
        Long o6 = op("Activación comercial de convenios", TipoOportunidad.ACTIVACION_COMERCIAL,
                "Activación en terreno", "Comunicación comercial ficticia", d(-8), comercial, Prioridad.ALTA,
                5, 4, EstadoOportunidad.EN_ESPERA_RESPUESTA, 2L, 2L, 2L, "", comercial);

        seg(o1, TipoAccion.INVESTIGACION_INICIAL, d(-14), "10:00", "Evento confirmado en fuentes públicas ficticias", "Primer contacto", d(-12), comercial);
        // Último seguimiento vencido: genera la alerta "Seguimiento atrasado" en la app.
        seg(o1, TipoAccion.PRIMER_CONTACTO, d(-12), "11:30", "Contacto inicial sin respuesta", "Llamada de seguimiento", d(-3), comercial);
        seg(o2, TipoAccion.ENVIO_PROPUESTA, d(-5), "09:00", "Propuesta enviada", "Confirmar recepción", d(3), comercial);
        seg(o4, TipoAccion.RECEPCION_RESPUESTA, d(-3), "15:00", "Participación confirmada", "Coordinar stand", d(5), supervisor);
        seg(o6, TipoAccion.LLAMADA, d(-1), "16:00", "Solicitud de condiciones", "Revisar respuesta", d(2), comercial);
        seg(o5, TipoAccion.CIERRE, d(-30), "17:00", "Oportunidad descartada por fecha", "", null, comercial);

        prop(o2, d(-5), "Convenio con stand y charla informativa (ficticio)", "Valor referencial ficticio", 90000, false, "");
        prop(o6, d(-1), "Activación con atención en terreno (ficticia)", "Requiere confirmar fechas", 45000, false, "");
        prop(o4, d(-20), "Participación institucional básica (ficticia)", "Stand básico", 120000, true, "Confirmada");

        for (Long id : new Long[]{o1, o2, o3, o4, o5, o6}) {
            Historial h = new Historial();
            h.setOportunidadId(id);
            h.setFecha(Fechas.ahora());
            h.setTipo("CREACION");
            h.setDescripcion("Oportunidad creada (dato ficticio)");
            h.setUsuarioId(comercial);
            historial.save(h);
        }
    }

    private Long op(String nombre, TipoOportunidad tipo, String descripcion, String fuente, String deteccion,
                    Long responsable, Prioridad prioridad, int potencial, int afinidad, EstadoOportunidad estado,
                    Long evento, Long organizacion, Long contacto, String observaciones, Long creadoPor) {
        Oportunidad o = new Oportunidad();
        o.setNombre(nombre);
        o.setTipo(tipo);
        o.setDescripcion(descripcion);
        o.setFuenteInformacion(fuente);
        o.setFechaDeteccion(deteccion);
        o.setResponsableId(responsable);
        o.setPrioridad(prioridad);
        o.setPotencialComercial(potencial);
        o.setAfinidadPublico(afinidad);
        o.setEstado(estado);
        o.setEventoId(evento);
        o.setOrganizacionId(organizacion);
        o.setContactoId(contacto);
        o.setFechaUltimaActualizacion(Fechas.ahora());
        o.setObservaciones(observaciones);
        o.setCreadoPorId(creadoPor);
        return oportunidades.save(o).getId();
    }

    private void seg(Long oportunidadId, TipoAccion tipo, String fecha, String hora, String resultado,
                     String proxima, String fechaProxima, Long usuario) {
        Seguimiento s = new Seguimiento();
        s.setOportunidadId(oportunidadId);
        s.setTipoAccion(tipo);
        s.setFecha(fecha);
        s.setHora(hora);
        s.setResultado(resultado);
        s.setProximaAccion(proxima);
        s.setFechaProximoSeguimiento(fechaProxima);
        s.setObservaciones("");
        s.setUsuarioId(usuario);
        seguimientos.save(s);
    }

    private void prop(Long oportunidadId, String fecha, String descripcion, String condiciones, long costo,
                      boolean respondida, String respuesta) {
        Propuesta p = new Propuesta();
        p.setOportunidadId(oportunidadId);
        p.setFechaEnvio(fecha);
        p.setDescripcion(descripcion);
        p.setCondicionesParticipacion(condiciones);
        p.setCostoReferencial(costo);
        p.setRespondida(respondida);
        p.setRespuesta(respuesta);
        propuestas.save(p);
    }
}
