package com.example.gestioneventos.eventos.config;

import com.example.gestioneventos.comun.Fechas;
import com.example.gestioneventos.eventos.modelo.*;
import com.example.gestioneventos.eventos.repositorio.ContactoRepository;
import com.example.gestioneventos.eventos.repositorio.EventoRepository;
import com.example.gestioneventos.eventos.repositorio.OrganizacionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Datos 100% ficticios: 4 organizaciones, 4 contactos y 5 eventos (ids 1..n, referenciados por oportunidades-service). */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final OrganizacionRepository organizaciones;
    private final ContactoRepository contactos;
    private final EventoRepository eventos;

    public DatosIniciales(OrganizacionRepository organizaciones, ContactoRepository contactos, EventoRepository eventos) {
        this.organizaciones = organizaciones;
        this.contactos = contactos;
        this.eventos = eventos;
    }

    @Override
    public void run(String... args) {
        if (organizaciones.count() > 0) {
            return;
        }
        String hoy = Fechas.hoy();

        Long org1 = org("Clínica Dental Demo Norte", TipoOrganizacion.EMPRESA, "Salud dental", "Puente Alto", "Región Metropolitana", "https://ejemplo.com/clinica-demo", "Trabajadores y familias");
        Long org2 = org("Municipalidad Demo", TipoOrganizacion.MUNICIPALIDAD, "Gobierno local", "Maipú", "Región Metropolitana", "https://ejemplo.com/municipio-demo", "Vecinos");
        Long org3 = org("Servicios Automotrices Demo Ltda.", TipoOrganizacion.EMPRESA, "Servicios automotrices", "Santiago", "Región Metropolitana", "", "Trabajadores del sector");
        Long org4 = org("Fundación Educativa Demo", TipoOrganizacion.ASOCIACION, "Educación", "Concepción", "Biobío", "", "Comunidad educativa");

        contacto("Contacto Demo A", org1, "Coordinadora de bienestar", AreaContacto.BIENESTAR, "contacto.a@ejemplo.com", "+56 9 0000 0001", MedioContacto.CORREO);
        contacto("Contacto Demo B", org2, "Jefa de desarrollo comunitario", AreaContacto.EVENTOS, "contacto.b@ejemplo.com", "+56 9 0000 0002", MedioContacto.TELEFONO);
        contacto("Contacto Demo C", org3, "Encargado de recursos humanos", AreaContacto.RECURSOS_HUMANOS, "contacto.c@ejemplo.com", "+56 9 0000 0003", MedioContacto.CORREO);
        contacto("Contacto Demo D", org4, "Coordinador de actividades", AreaContacto.EVENTOS, "contacto.d@ejemplo.com", "+56 9 0000 0004", MedioContacto.PRESENCIAL);

        evento("Feria de beneficios demo", TipoOportunidad.FERIA_EMPRESARIAL, "Feria ficticia de convenios para trabajadores",
                Fechas.sumarDias(hoy, 5), "10:00-18:00", "Espacio ficticio central", "Puente Alto", "Región Metropolitana", org1,
                "Trabajadores y familias", "Trabajadores de empresas", 300, "Stand sujeto a disponibilidad",
                "Propuesta enviada con 3 días de anticipación", 150000, 4);
        evento("Jornada municipal de salud demo", TipoOportunidad.JORNADA_BENEFICIOS, "Jornada ficticia de beneficios para vecinos",
                Fechas.sumarDias(hoy, 20), "09:00-14:00", "Plaza ficticia", "Maipú", "Región Metropolitana", org2,
                "Vecinos y familias", "Vecinos de la comuna", 500, "Inscripción previa", "Stand de 3 metros", 80000, 6);
        evento("Actividad de trabajadores demo", TipoOportunidad.ACTIVIDAD_TRABAJADORES, "Actividad ficticia de bienestar",
                Fechas.sumarDias(hoy, 40), "12:00-16:00", "Sala ficticia", "Santiago", "Región Metropolitana", org3,
                "150 trabajadores", "Trabajadores del sector", 150, "Cupos limitados", "Confirmar aforo", 60000, 2);
        evento("Feria institucional demo", TipoOportunidad.FERIA_INSTITUCIONAL, "Feria ficticia institucional",
                Fechas.sumarDias(hoy, 10), "11:00-17:00", "Recinto ficticio", "Concepción", "Biobío", org4,
                "800 personas", "Comunidad educativa", 800, "Postulación", "Documentos de postulación", 120000, 5);
        evento("Evento corporativo demo finalizado", TipoOportunidad.EVENTO_CORPORATIVO, "Evento ficticio ya realizado",
                Fechas.sumarDias(hoy, -10), "15:00-18:00", "Oficina ficticia", "Santiago", "Región Metropolitana", org3,
                "80 personas", "Colaboradores", 80, "Invitación", "Ninguno", 0, 1);
    }

    private Long org(String nombre, TipoOrganizacion tipo, String rubro, String comuna, String region, String web, String publico) {
        Organizacion o = new Organizacion();
        o.setNombre(nombre);
        o.setTipo(tipo);
        o.setRubro(rubro);
        o.setComuna(comuna);
        o.setRegion(region);
        o.setSitioWeb(web);
        o.setPublicoAsociado(publico);
        o.setObservaciones("Registro ficticio");
        return organizaciones.save(o).getId();
    }

    private void contacto(String nombre, Long orgId, String cargo, AreaContacto area, String correo, String telefono, MedioContacto medio) {
        Contacto c = new Contacto();
        c.setNombre(nombre);
        c.setOrganizacionId(orgId);
        c.setCargo(cargo);
        c.setArea(area);
        c.setCorreo(correo);
        c.setTelefono(telefono);
        c.setMedioPreferido(medio);
        c.setObservaciones("");
        contactos.save(c);
    }

    private void evento(String nombre, TipoOportunidad tipo, String descripcion, String fecha, String horario,
                        String ubicacion, String comuna, String region, Long orgId, String publicoEsperado,
                        String publicoObjetivo, int asistentes, String condiciones, String requisitos, long costo, int espacios) {
        Evento e = new Evento();
        e.setNombre(nombre);
        e.setTipo(tipo);
        e.setDescripcion(descripcion);
        e.setFechaInicio(fecha);
        e.setFechaTermino(fecha);
        e.setHorario(horario);
        e.setUbicacion(ubicacion);
        e.setComuna(comuna);
        e.setRegion(region);
        e.setOrganizacionId(orgId);
        e.setPublicoEsperado(publicoEsperado);
        e.setPublicoObjetivo(publicoObjetivo);
        e.setCantidadAsistentes(asistentes);
        e.setCondicionesParticipacion(condiciones);
        e.setRequisitos(requisitos);
        e.setCostoReferencial(costo);
        e.setEspaciosDisponibles(espacios);
        e.setObservaciones("Dato ficticio");
        eventos.save(e);
    }
}
