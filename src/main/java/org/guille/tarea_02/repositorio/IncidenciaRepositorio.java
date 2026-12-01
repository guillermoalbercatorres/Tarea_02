package org.guille.tarea_02.repositorio;

import org.guille.tarea_02.modelo.Incidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidenciaRepositorio extends JpaRepository<Incidencia, Integer> {
    List<Incidencia> findByUsuarioId(Long usuarioId);
}
