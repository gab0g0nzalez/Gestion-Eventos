package com.example.gestioneventos.usuarios.dto;

import com.example.gestioneventos.usuarios.modelo.Perfil;
import com.example.gestioneventos.usuarios.modelo.Usuario;

/** Vista pública del usuario: nunca incluye la clave ni su hash. */
public record UsuarioDto(Long id, String nombre, String correo, Perfil perfil, String area, String zona,
                         boolean activo, String fechaCreacion, String fechaActualizacion) {

    public static UsuarioDto de(Usuario u) {
        return new UsuarioDto(u.getId(), u.getNombre(), u.getCorreo(), u.getPerfil(), u.getArea(),
                u.getZona(), u.isActivo(), u.getFechaCreacion(), u.getFechaActualizacion());
    }
}
