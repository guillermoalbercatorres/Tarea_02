package org.guille.tarea_02.servicio;

import lombok.AllArgsConstructor;
import org.guille.tarea_02.modelo.AuthUser;
import org.guille.tarea_02.modelo.Incidencia;
import org.guille.tarea_02.dto.IncidenciaRequest;
import org.guille.tarea_02.repositorio.AuthUserRepository;
import org.guille.tarea_02.repositorio.IncidenciaRepositorio;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class IncidenciaService {
    private final IncidenciaRepositorio incidenciaRepositorio;
    private final AuthUserRepository authUserRepository;

    public List<Incidencia> findAll() {
        return incidenciaRepositorio.findAll();
    }

    public Optional<Incidencia> findById(Integer id, Authentication authentication) {
        Optional<Incidencia> encontrada = incidenciaRepositorio.findById(id);
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TECNICO") || a.getAuthority().equals("ROLE_ADMIN"))) return encontrada;
        return encontrada.filter(i -> i.getUsuario().getEmail().equals(authentication.getName()));
    }

    public Incidencia create(IncidenciaRequest request, String email) {
        AuthUser autor = authUserRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Incidencia incidencia = new Incidencia();
        incidencia.setTitulo(request.titulo());
        incidencia.setDescripcion(request.descripcion());
        incidencia.setUsuario(autor);
        return incidenciaRepositorio.save(incidencia);
    }


    public List<Incidencia> findByAutentication(Authentication authentication) {
        AuthUser autor = authUserRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TECNICO") || a.getAuthority().equals("ROLE_ADMIN"))) return incidenciaRepositorio.findAll();
        return incidenciaRepositorio.findByUsuarioId(autor.getId());
    }



    public Optional<Incidencia> update(Integer id, Incidencia.Estado estado) {
        return incidenciaRepositorio.findById(id).map(actual -> {
            actual.setEstado(estado);
            return incidenciaRepositorio.save(actual);
        });
    }

    public boolean delete(Integer id) {
        if (!incidenciaRepositorio.existsById(id)) return false;
        incidenciaRepositorio.deleteById(id);
        return true;
    }
}
