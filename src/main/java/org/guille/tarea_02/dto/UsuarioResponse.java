package org.guille.tarea_02.dto;

import org.guille.tarea_02.modelo.AuthUser;

public record UsuarioResponse(Long id, String nombre, String email, String roles) {
    public static UsuarioResponse from(AuthUser usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRoles());
    }
}
