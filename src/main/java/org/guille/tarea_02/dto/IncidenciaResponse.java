package org.guille.tarea_02.dto;

import org.guille.tarea_02.modelo.Incidencia;

import java.time.LocalDate;

public record IncidenciaResponse(
        Integer id,
        String titulo,
        String descripcion,
        LocalDate fecha_de_creacion,
        LocalDate fecha_final,
        Incidencia.Estado estado,
        UsuarioResponse usuario
) {
    public static IncidenciaResponse from(Incidencia incidencia) {
        return new IncidenciaResponse(
                incidencia.getId(),
                incidencia.getTitulo(),
                incidencia.getDescripcion(),
                incidencia.getFecha_de_creacion(),
                incidencia.getFecha_final(),
                incidencia.getEstado(),
                UsuarioResponse.from(incidencia.getUsuario())
        );
    }
}
