package com.example.gestioneventos.oportunidades.servicio;

import com.example.gestioneventos.comun.Fechas;
import com.example.gestioneventos.comun.RecursoNoEncontradoException;
import com.example.gestioneventos.comun.SolicitudInvalidaException;
import com.example.gestioneventos.oportunidades.cliente.EventosClient;
import com.example.gestioneventos.oportunidades.modelo.*;
import com.example.gestioneventos.oportunidades.repositorio.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/** Lógica de negocio de oportunidades. Cada cambio relevante deja una fila en el historial (auditoría). */
@Service
@Transactional
public class OportunidadService {

    private final OportunidadRepository oportunidades;
    private final SeguimientoRepository seguimientos;
    private final PropuestaRepository propuestas;
    private final HistorialRepository historial;
    private final ResultadoRepository resultados;
    private final EventosClient eventos;
    private final EvidenciaRepository evidencias;
    private final EvidenciaContenidoRepository contenidos;

    /** Tamaño máximo de un archivo adjunto (10 MB). */
    public static final long TAMANO_MAXIMO = 10L * 1024 * 1024;

    public OportunidadService(OportunidadRepository oportunidades, SeguimientoRepository seguimientos,
                              PropuestaRepository propuestas, HistorialRepository historial,
                              ResultadoRepository resultados, EventosClient eventos,
                              EvidenciaRepository evidencias, EvidenciaContenidoRepository contenidos) {
        this.evidencias = evidencias;
        this.contenidos = contenidos;
        this.oportunidades = oportunidades;
        this.seguimientos = seguimientos;
        this.propuestas = propuestas;
        this.historial = historial;
        this.resultados = resultados;
        this.eventos = eventos;
    }

    // ---------- Consultas ----------

    @Transactional(readOnly = true)
    public List<Oportunidad> listar() {
        return oportunidades.findAll(Sort.by(Sort.Direction.DESC, "fechaUltimaActualizacion"));
    }

    @Transactional(readOnly = true)
    public Oportunidad obtener(Long id) {
        return oportunidades.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Oportunidad " + id + " no encontrada"));
    }

    @Transactional(readOnly = true)
    public List<Seguimiento> listarSeguimientos() {
        return seguimientos.findAll(Sort.by(Sort.Direction.DESC, "fecha", "hora"));
    }

    @Transactional(readOnly = true)
    public List<Propuesta> listarPropuestas() {
        return propuestas.findAll(Sort.by(Sort.Direction.DESC, "fechaEnvio"));
    }

    @Transactional(readOnly = true)
    public List<Historial> listarHistorial() {
        return historial.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public List<Resultado> listarResultados() {
        return resultados.findAll();
    }

    /** Usado por eventos-service antes de eliminar un evento, organización o contacto. */
    @Transactional(readOnly = true)
    public long contar(Long eventoId, Long organizacionId, Long contactoId) {
        if (eventoId != null) return oportunidades.countByEventoId(eventoId);
        if (organizacionId != null) return oportunidades.countByOrganizacionId(organizacionId);
        if (contactoId != null) return oportunidades.countByContactoId(contactoId);
        throw new SolicitudInvalidaException("Indique eventoId, organizacionId o contactoId");
    }

    // ---------- Oportunidades ----------

    public Oportunidad crear(Oportunidad o, Long usuarioId) {
        validar(o);
        o.setId(null);
        o.setFechaUltimaActualizacion(Fechas.ahora());
        if (o.getCreadoPorId() == null) {
            o.setCreadoPorId(usuarioId);
        }
        Oportunidad creada = oportunidades.save(o);
        registrarHistorial(creada.getId(), "CREACION", "Oportunidad creada", usuarioId);
        return creada;
    }

    public Oportunidad actualizar(Long id, Oportunidad o, Long usuarioId) {
        Oportunidad existente = obtener(id);
        validar(o);
        o.setId(id);
        o.setCreadoPorId(existente.getCreadoPorId());
        o.setFechaUltimaActualizacion(Fechas.ahora());
        Oportunidad guardada = oportunidades.save(o);
        registrarHistorial(id, "EDICION", "Datos generales actualizados", usuarioId);
        return guardada;
    }

    public Oportunidad cambiarEstado(Long id, EstadoOportunidad nuevo, Long usuarioId) {
        return modificar(id, usuarioId, actual -> {
            if (actual.getEstado() == nuevo) return null;
            String descripcion = "Estado: " + actual.getEstado().getEtiqueta() + " → " + nuevo.getEtiqueta();
            actual.setEstado(nuevo);
            return descripcion;
        });
    }

    public Oportunidad cambiarPrioridad(Long id, Prioridad nueva, Long usuarioId) {
        return modificar(id, usuarioId, actual -> {
            if (actual.getPrioridad() == nueva) return null;
            String descripcion = "Prioridad: " + actual.getPrioridad().getEtiqueta() + " → " + nueva.getEtiqueta();
            actual.setPrioridad(nueva);
            return descripcion;
        });
    }

    public Oportunidad asignarResponsable(Long id, Long responsableId, Long usuarioId) {
        return modificar(id, usuarioId, actual -> {
            if (Objects.equals(actual.getResponsableId(), responsableId)) return null;
            actual.setResponsableId(responsableId);
            return "Responsable reasignado";
        });
    }

    /** Elimina la oportunidad con sus seguimientos, propuestas, historial y resultado. */
    public void eliminar(Long id) {
        Oportunidad existente = obtener(id);
        seguimientos.deleteByOportunidadId(id);
        propuestas.deleteByOportunidadId(id);
        historial.deleteByOportunidadId(id);
        for (Evidencia e : evidencias.findByOportunidadId(id)) {
            contenidos.deleteById(e.getId());
            evidencias.delete(e);
        }
        if (resultados.existsById(id)) {
            resultados.deleteById(id);
        }
        oportunidades.delete(existente);
    }

    // ---------- Seguimientos, propuestas y resultados ----------

    public Seguimiento registrarSeguimiento(Long oportunidadId, Seguimiento s, Long usuarioId) {
        Oportunidad oportunidad = obtener(oportunidadId);
        s.setId(null);
        s.setOportunidadId(oportunidadId);
        s.setUsuarioId(usuarioId);
        if (s.getFechaProximoSeguimiento() != null && s.getFechaProximoSeguimiento().isBlank()) {
            s.setFechaProximoSeguimiento(null);
        }
        validarSeguimiento(s);
        Seguimiento guardado = seguimientos.save(s);

        oportunidad.setFechaUltimaActualizacion(Fechas.ahora());
        oportunidades.save(oportunidad);
        if (oportunidad.getContactoId() != null) {
            eventos.registrarUltimoContacto(oportunidad.getContactoId(), s.getFecha());
        }
        registrarHistorial(oportunidadId, "SEGUIMIENTO", s.getTipoAccion().getEtiqueta() + ": " + s.getResultado(), usuarioId);
        return guardado;
    }

    public Propuesta registrarPropuesta(Long oportunidadId, Propuesta p, Long usuarioId) {
        obtener(oportunidadId);
        p.setId(null);
        p.setOportunidadId(oportunidadId);
        p.setRespondida(false);
        p.setRespuesta("");
        Propuesta guardada = propuestas.save(p);
        modificar(oportunidadId, usuarioId, actual -> {
            actual.setEstado(EstadoOportunidad.PROPUESTA_ENVIADA);
            return "Propuesta enviada (" + p.getFechaEnvio() + ")";
        });
        return guardada;
    }

    public Propuesta responderPropuesta(Long propuestaId, String respuesta, Long usuarioId) {
        Propuesta p = propuestas.findById(propuestaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Propuesta " + propuestaId + " no encontrada"));
        p.setRespondida(true);
        p.setRespuesta(respuesta.trim());
        Propuesta guardada = propuestas.save(p);
        registrarHistorial(p.getOportunidadId(), "PROPUESTA", "Respuesta a propuesta: " + respuesta.trim(), usuarioId);
        return guardada;
    }

    public Resultado guardarResultado(Long oportunidadId, Resultado r, Long usuarioId) {
        obtener(oportunidadId);
        r.setOportunidadId(oportunidadId);
        Resultado guardado = resultados.save(r);
        registrarHistorial(oportunidadId, "RESULTADO", "Resultado registrado: " + r.getEstadoFinal(), usuarioId);
        return guardado;
    }

    // ---------- Evidencias (fotos y documentos) ----------

    @Transactional(readOnly = true)
    public List<Evidencia> listarEvidencias() {
        return evidencias.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Evidencia obtenerEvidencia(Long id) {
        return evidencias.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Evidencia " + id + " no encontrada"));
    }

    @Transactional(readOnly = true)
    public byte[] contenidoEvidencia(Long id) {
        return contenidos.findById(id)
                .map(EvidenciaContenido::getDatos)
                .orElseThrow(() -> new RecursoNoEncontradoException("Archivo de la evidencia " + id + " no encontrado"));
    }

    public Evidencia adjuntarEvidencia(Long oportunidadId, String nombre, String tipo, byte[] datos, Long usuarioId) {
        obtener(oportunidadId);
        if (datos == null || datos.length == 0) {
            throw new SolicitudInvalidaException("El archivo está vacío");
        }
        if (datos.length > TAMANO_MAXIMO) {
            throw new SolicitudInvalidaException("El archivo supera el máximo de 10 MB");
        }
        String tipoContenido = tipo == null || tipo.isBlank() ? "application/octet-stream" : tipo;
        if (!tipoPermitido(tipoContenido)) {
            throw new SolicitudInvalidaException("Solo se aceptan fotos (imágenes), PDF, texto y documentos de Office");
        }
        Evidencia e = new Evidencia();
        e.setOportunidadId(oportunidadId);
        e.setNombreArchivo(nombre == null || nombre.isBlank() ? "archivo" : nombre);
        e.setTipoContenido(tipoContenido);
        e.setTamano(datos.length);
        e.setFecha(Fechas.ahora());
        e.setUsuarioId(usuarioId);
        Evidencia guardada = evidencias.save(e);
        contenidos.save(new EvidenciaContenido(guardada.getId(), datos));
        registrarHistorial(oportunidadId, "EVIDENCIA", "Evidencia adjunta: " + guardada.getNombreArchivo(), usuarioId);
        return guardada;
    }

    public void eliminarEvidencia(Long id, Long usuarioId) {
        Evidencia e = obtenerEvidencia(id);
        contenidos.deleteById(id);
        evidencias.delete(e);
        registrarHistorial(e.getOportunidadId(), "EVIDENCIA", "Evidencia eliminada: " + e.getNombreArchivo(), usuarioId);
    }

    static boolean tipoPermitido(String tipo) {
        String t = tipo.toLowerCase();
        return t.startsWith("image/") || t.equals("application/pdf") || t.startsWith("text/")
                || t.equals("application/msword") || t.startsWith("application/vnd.openxmlformats-officedocument")
                || t.startsWith("application/vnd.ms-");
    }

    // ---------- Internos ----------

    /** Aplica un cambio y, si hubo cambio real (el lambda devuelve la descripción), lo deja en el historial. */
    private Oportunidad modificar(Long id, Long usuarioId, Function<Oportunidad, String> cambio) {
        Oportunidad actual = obtener(id);
        String descripcion = cambio.apply(actual);
        if (descripcion == null) {
            return actual;
        }
        actual.setFechaUltimaActualizacion(Fechas.ahora());
        Oportunidad guardada = oportunidades.save(actual);
        registrarHistorial(id, "ESTADO", descripcion, usuarioId);
        return guardada;
    }

    private void registrarHistorial(Long oportunidadId, String tipo, String descripcion, Long usuarioId) {
        Historial h = new Historial();
        h.setOportunidadId(oportunidadId);
        h.setFecha(Fechas.ahora());
        h.setTipo(tipo);
        h.setDescripcion(descripcion);
        h.setUsuarioId(usuarioId);
        historial.save(h);
    }

    private void validar(Oportunidad o) {
        if (!Fechas.esValida(o.getFechaDeteccion())) {
            throw new SolicitudInvalidaException("La fecha de detección es obligatoria (AAAA-MM-DD)");
        }
    }

    private void validarSeguimiento(Seguimiento s) {
        if (!Fechas.esValida(s.getFecha())) {
            throw new SolicitudInvalidaException("La fecha del seguimiento es obligatoria (AAAA-MM-DD)");
        }
        String proximo = s.getFechaProximoSeguimiento();
        if (proximo != null) {
            if (!Fechas.esValida(proximo)) {
                throw new SolicitudInvalidaException("La fecha del próximo seguimiento debe ser AAAA-MM-DD");
            }
            if (proximo.compareTo(s.getFecha()) < 0) {
                throw new SolicitudInvalidaException("El próximo seguimiento no puede ser anterior al seguimiento");
            }
        }
    }
}
