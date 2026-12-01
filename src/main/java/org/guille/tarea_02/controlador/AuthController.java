package org.guille.tarea_02.controlador;

import org.guille.tarea_02.dto.LoginRequest;
import org.guille.tarea_02.dto.RegisterRequest;
import org.guille.tarea_02.dto.UsuarioResponse;
import org.guille.tarea_02.modelo.AuthUser;
import org.guille.tarea_02.repositorio.AuthUserRepository;
import org.guille.tarea_02.servicio.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuthUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
                          AuthUserRepository repository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
            return ResponseEntity.ok(Map.of("token", jwtService.generateToken(authentication)));
        } catch (AuthenticationException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales incorrectas"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        if (repository.existsByEmail(request.email())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "El email ya está registrado"));
        }
        AuthUser user = new AuthUser(
                request.nombre(),
                request.n_aula(),
                request.n_equipo(),
                request.email(),
                passwordEncoder.encode(request.password()),
                "ROLE_USER"
        );
        repository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Usuario registrado correctamente"));
    }

    @GetMapping("/user")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UsuarioResponse> findAll() {
        return repository.findAll().stream().map(UsuarioResponse::from).toList();
    }

    @PutMapping("/user-role/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String rol = request == null ? null : request.get("rol");
        if (rol == null || !List.of("ROLE_USER", "ROLE_TECNICO", "ROLE_ADMIN").contains(rol)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Rol no admitido"));
        }
        return repository.findById(id)
                .map(usuario -> {
                    usuario.setRoles(rol);
                    return repository.save(usuario);
                }).map(UsuarioResponse::from).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
