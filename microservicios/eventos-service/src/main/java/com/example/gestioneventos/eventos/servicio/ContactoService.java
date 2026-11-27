package com.example.gestioneventos.eventos.servicio;

import com.example.gestioneventos.comun.ConflictoException;
import com.example.gestioneventos.comun.RecursoNoEncontradoException;
import com.example.gestioneventos.comun.SolicitudInvalidaException;
import com.example.gestioneventos.eventos.cliente.OportunidadesClient;
import com.example.gestioneventos.eventos.modelo.Contacto;
import com.example.gestioneventos.eventos.repositorio.ContactoRepository;
import com.example.gestioneventos.eventos.repositorio.OrganizacionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

@Service
@Transactional
public class ContactoService {

    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final ContactoRepository contactos;
    private final OrganizacionRepository organizaciones;
    private final OportunidadesClient oportunidades;

    public ContactoService(ContactoRepository contactos, OrganizacionRepository organizaciones,
                           OportunidadesClient oportunidades) {
        this.contactos = contactos;
        this.organizaciones = organizaciones;
        this.oportunidades = oportunidades;
    }

    @Transactional(readOnly = true)
    public List<Contacto> listar() {
        return contactos.findAll(Sort.by("nombre"));
    }

    @Transactional(readOnly = true)
    public Contacto obtener(Long id) {
        return contactos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Contacto " + id + " no encontrado"));
    }

    public Contacto crear(Contacto c) {
        validar(c);
        c.setId(null);
        return contactos.save(c);
    }

    public Contacto actualizar(Long id, Contacto c) {
        obtener(id);
        validar(c);
        c.setId(id);
        return contactos.save(c);
    }

    /** Lo invoca oportunidades-service cuando se registra un seguimiento. */
    public Contacto registrarUltimoContacto(Long id, String fecha) {
        Contacto c = obtener(id);
        c.setFechaUltimoContacto(fecha);
        return contactos.save(c);
    }

    /** Un contacto no se elimina mientras alguna oportunidad lo tenga asignado. */
    public void eliminar(Long id) {
        Contacto existente = obtener(id);
        long asignadas = oportunidades.contarPorContacto(id);
        if (asignadas > 0) {
            throw new ConflictoException("Está asignado a " + asignadas
                    + " oportunidad(es). Quítelo de esas oportunidades primero.");
        }
        contactos.delete(existente);
    }

    private void validar(Contacto c) {
        boolean sinCorreo = c.getCorreo() == null || c.getCorreo().isBlank();
        boolean sinTelefono = c.getTelefono() == null || c.getTelefono().isBlank();
        if (sinCorreo && sinTelefono) {
            throw new SolicitudInvalidaException("Ingrese un correo o teléfono");
        }
        if (!sinCorreo && !CORREO.matcher(c.getCorreo().trim()).matches()) {
            throw new SolicitudInvalidaException("Correo inválido");
        }
        if (c.getOrganizacionId() == null || !organizaciones.existsById(c.getOrganizacionId())) {
            throw new SolicitudInvalidaException("La organización indicada no existe");
        }
    }
}
