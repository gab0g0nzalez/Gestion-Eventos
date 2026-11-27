package com.example.gestioneventos.usuarios.servicio;

import com.example.gestioneventos.comun.ConflictoException;
import com.example.gestioneventos.comun.CredencialesInvalidasException;
import com.example.gestioneventos.comun.Fechas;
import com.example.gestioneventos.comun.RecursoNoEncontradoException;
import com.example.gestioneventos.usuarios.dto.ActualizarUsuarioRequest;
import com.example.gestioneventos.usuarios.dto.LoginRequest;
import com.example.gestioneventos.usuarios.dto.RegistroRequest;
import com.example.gestioneventos.usuarios.modelo.Perfil;
import com.example.gestioneventos.usuarios.modelo.Usuario;
import com.example.gestioneventos.usuarios.repositorio.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository repositorio;
    private final PasswordEncoder codificador;

    public UsuarioService(UsuarioRepository repositorio, PasswordEncoder codificador) {
        this.repositorio = repositorio;
        this.codificador = codificador;
    }

    public Usuario registrar(RegistroRequest datos) {
        String correo = datos.correo().trim();
        if (repositorio.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo");
        }
        String ahora = Fechas.ahora();
        Usuario u = new Usuario();
        u.setNombre(datos.nombre().trim());
        u.setCorreo(correo);
        u.setClaveHash(codificador.encode(datos.clave()));
        u.setPerfil(Perfil.COMERCIAL);
        u.setArea(datos.area().trim());
        u.setZona(datos.zona().trim());
        u.setActivo(true);
        u.setFechaCreacion(ahora);
        u.setFechaActualizacion(ahora);
        return repositorio.save(u);
    }

    @Transactional(readOnly = true)
    public Usuario iniciarSesion(LoginRequest datos) {
        Usuario u = repositorio.findByCorreoIgnoreCase(datos.correo().trim())
                .orElseThrow(() -> new CredencialesInvalidasException("Correo o clave incorrectos"));
        if (!u.isActivo() || !codificador.matches(datos.clave(), u.getClaveHash())) {
            throw new CredencialesInvalidasException("Correo o clave incorrectos");
        }
        return u;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repositorio.findAll(Sort.by("nombre"));
    }

    @Transactional(readOnly = true)
    public Usuario obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + id + " no encontrado"));
    }

    public Usuario actualizar(Long id, ActualizarUsuarioRequest datos) {
        Usuario u = obtener(id);
        u.setNombre(datos.nombre().trim());
        u.setArea(datos.area().trim());
        u.setZona(datos.zona().trim());
        u.setPerfil(datos.perfil());
        u.setActivo(datos.activo());
        u.setFechaActualizacion(Fechas.ahora());
        return repositorio.save(u);
    }

    public void eliminar(Long id) {
        repositorio.delete(obtener(id));
    }
}
