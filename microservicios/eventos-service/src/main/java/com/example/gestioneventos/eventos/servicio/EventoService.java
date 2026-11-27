package com.example.gestioneventos.eventos.servicio;

import com.example.gestioneventos.comun.ConflictoException;
import com.example.gestioneventos.comun.Fechas;
import com.example.gestioneventos.comun.RecursoNoEncontradoException;
import com.example.gestioneventos.comun.SolicitudInvalidaException;
import com.example.gestioneventos.eventos.cliente.OportunidadesClient;
import com.example.gestioneventos.eventos.modelo.Evento;
import com.example.gestioneventos.eventos.repositorio.EventoRepository;
import com.example.gestioneventos.eventos.repositorio.OrganizacionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EventoService {

    private final EventoRepository eventos;
    private final OrganizacionRepository organizaciones;
    private final OportunidadesClient oportunidades;

    public EventoService(EventoRepository eventos, OrganizacionRepository organizaciones,
                         OportunidadesClient oportunidades) {
        this.eventos = eventos;
        this.organizaciones = organizaciones;
        this.oportunidades = oportunidades;
    }

    @Transactional(readOnly = true)
    public List<Evento> listar() {
        return eventos.findAll(Sort.by("fechaInicio"));
    }

    @Transactional(readOnly = true)
    public Evento obtener(Long id) {
        return eventos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento " + id + " no encontrado"));
    }

    public Evento crear(Evento e) {
        validar(e);
        e.setId(null);
        return eventos.save(e);
    }

    public Evento actualizar(Long id, Evento e) {
        obtener(id);
        validar(e);
        e.setId(id);
        return eventos.save(e);
    }

    /** Un evento no se elimina mientras tenga oportunidades asociadas. */
    public void eliminar(Long id) {
        Evento existente = obtener(id);
        long asociadas = oportunidades.contarPorEvento(id);
        if (asociadas > 0) {
            throw new ConflictoException("Tiene " + asociadas + " oportunidad(es) asociada(s). Elimínelas primero.");
        }
        eventos.delete(existente);
    }

    private void validar(Evento e) {
        if (!Fechas.esValida(e.getFechaInicio())) {
            throw new SolicitudInvalidaException("La fecha de inicio es obligatoria (AAAA-MM-DD)");
        }
        if (!Fechas.esValida(e.getFechaTermino())) {
            throw new SolicitudInvalidaException("La fecha de término es obligatoria (AAAA-MM-DD)");
        }
        if (e.getFechaTermino().compareTo(e.getFechaInicio()) < 0) {
            throw new SolicitudInvalidaException("La fecha de término debe ser igual o posterior a la de inicio");
        }
        if (!Fechas.esHorarioValido(e.getHorario())) {
            throw new SolicitudInvalidaException("El horario debe tener formato HH:MM-HH:MM");
        }
        if (e.getOrganizacionId() == null || !organizaciones.existsById(e.getOrganizacionId())) {
            throw new SolicitudInvalidaException("La organización indicada no existe");
        }
    }
}
