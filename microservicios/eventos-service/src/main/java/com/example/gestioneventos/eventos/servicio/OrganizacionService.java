package com.example.gestioneventos.eventos.servicio;

import com.example.gestioneventos.comun.ConflictoException;
import com.example.gestioneventos.comun.RecursoNoEncontradoException;
import com.example.gestioneventos.eventos.cliente.OportunidadesClient;
import com.example.gestioneventos.eventos.modelo.Organizacion;
import com.example.gestioneventos.eventos.repositorio.ContactoRepository;
import com.example.gestioneventos.eventos.repositorio.EventoRepository;
import com.example.gestioneventos.eventos.repositorio.OrganizacionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrganizacionService {

    private final OrganizacionRepository organizaciones;
    private final EventoRepository eventos;
    private final ContactoRepository contactos;
    private final OportunidadesClient oportunidades;

    public OrganizacionService(OrganizacionRepository organizaciones, EventoRepository eventos,
                               ContactoRepository contactos, OportunidadesClient oportunidades) {
        this.organizaciones = organizaciones;
        this.eventos = eventos;
        this.contactos = contactos;
        this.oportunidades = oportunidades;
    }

    @Transactional(readOnly = true)
    public List<Organizacion> listar() {
        return organizaciones.findAll(Sort.by("nombre"));
    }

    @Transactional(readOnly = true)
    public Organizacion obtener(Long id) {
        return organizaciones.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Organización " + id + " no encontrada"));
    }

    public Organizacion crear(Organizacion o) {
        o.setId(null);
        return organizaciones.save(o);
    }

    public Organizacion actualizar(Long id, Organizacion o) {
        obtener(id);
        o.setId(id);
        return organizaciones.save(o);
    }

    /** Una organización no se elimina mientras tenga eventos, contactos u oportunidades. */
    public void eliminar(Long id) {
        Organizacion existente = obtener(id);
        long nEventos = eventos.countByOrganizacionId(id);
        long nContactos = contactos.countByOrganizacionId(id);
        long nOportunidades = oportunidades.contarPorOrganizacion(id);

        List<String> dependencias = new ArrayList<>();
        if (nEventos > 0) dependencias.add(nEventos + " evento(s)");
        if (nContactos > 0) dependencias.add(nContactos + " contacto(s)");
        if (nOportunidades > 0) dependencias.add(nOportunidades + " oportunidad(es)");
        if (!dependencias.isEmpty()) {
            throw new ConflictoException("Tiene " + String.join(", ", dependencias)
                    + " asociado(s). Elimínelos o reasígnelos primero.");
        }
        organizaciones.delete(existente);
    }
}
