package com.example.gestioneventos.usuarios.config;

import com.example.gestioneventos.comun.Fechas;
import com.example.gestioneventos.usuarios.modelo.Perfil;
import com.example.gestioneventos.usuarios.modelo.Usuario;
import com.example.gestioneventos.usuarios.repositorio.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Carga tres usuarios ficticios si la base está vacía (ids 1, 2 y 3; los otros servicios los referencian).
 * Credenciales de prueba: comercial@ejemplo.com / 123456
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepository repositorio;
    private final PasswordEncoder codificador;

    public DatosIniciales(UsuarioRepository repositorio, PasswordEncoder codificador) {
        this.repositorio = repositorio;
        this.codificador = codificador;
    }

    @Override
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        crear("Ejecutivo Demo", "comercial@ejemplo.com", Perfil.COMERCIAL, "Convenios corporativos", "Región Metropolitana");
        crear("Supervisora Demo", "supervisor@ejemplo.com", Perfil.SUPERVISOR, "Supervisión comercial", "Región Metropolitana");
        crear("Marketing Demo", "marketing@ejemplo.com", Perfil.MARKETING, "Comunicaciones", "Valparaíso");
    }

    private void crear(String nombre, String correo, Perfil perfil, String area, String zona) {
        String ahora = Fechas.ahora();
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setClaveHash(codificador.encode("123456"));
        u.setPerfil(perfil);
        u.setArea(area);
        u.setZona(zona);
        u.setActivo(true);
        u.setFechaCreacion(ahora);
        u.setFechaActualizacion(ahora);
        repositorio.save(u);
    }
}
