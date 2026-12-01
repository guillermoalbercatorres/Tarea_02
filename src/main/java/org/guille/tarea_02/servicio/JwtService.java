package org.guille.tarea_02.servicio;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.guille.tarea_02.modelo.AuthUser;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {
    private final SecretKey secretKey;
    private final long expiration;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration:86400000}") long expiration) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expiration = expiration;
    }

    public String generateToken(Authentication authentication) {
        AuthUser user = (AuthUser) authentication.getPrincipal();
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(role -> role.startsWith("ROLE_"))
                .toList();

        Date now = new Date();
        return Jwts.builder()
                .subject(user.getEmail())
                .issuer("spring-api")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiration))
                .claim("roles", roles)
                .claim("id", user.getId())
                .claim("tipo", "acceso")
                .signWith(secretKey)
                .compact();
    }

    public SecretKey getSecretKey() { return secretKey; }
}
