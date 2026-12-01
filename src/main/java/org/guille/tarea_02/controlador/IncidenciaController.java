package org.guille.tarea_02.controlador;

import org.guille.tarea_02.dto.IncidenciaRequest;
import org.guille.tarea_02.dto.IncidenciaResponse;
import org.guille.tarea_02.dto.EstadoIncidenciaRequest;
import org.guille.tarea_02.servicio.IncidenciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incidencias")
public class IncidenciaController {
    private final IncidenciaService service;

    public IncidenciaController(IncidenciaService service) {
        this.service = service;
    }

    @GetMapping("/all")
    public List<IncidenciaResponse> findAll() {
        return service.findAll().stream().map(IncidenciaResponse::from).toList();
    }



    @GetMapping
    public List<IncidenciaResponse> findByUuser(Authentication authentication) {
        return service.findByAutentication(authentication).stream().map(IncidenciaResponse::from).toList();
    }



    @GetMapping("/{id}")
    public ResponseEntity<IncidenciaResponse> findById(@PathVariable Integer id, Authentication authentication) {
        return service.findById(id, authentication).map(IncidenciaResponse::from).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<IncidenciaResponse> create(
            @Valid @RequestBody IncidenciaRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(IncidenciaResponse.from(service.create(request, authentication.getName())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncidenciaResponse> update(@PathVariable Integer id,
                                               @RequestBody EstadoIncidenciaRequest request) {
        if (request == null || request.estado() == null) {
            return ResponseEntity.badRequest().build();
        }
        return service.update(id, request.estado()).map(IncidenciaResponse::from).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        return service.delete(id) ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
