# Instrucciones del proyecto

## Tecnologías
- Backend Java 25 con Spring Boot, Spring MVC, Spring Security, Spring Data JPA, Hibernate y MySQL.
- Autenticación stateless con JWT HMAC y contraseñas BCrypt.
- Frontend básico en HTML, CSS y JavaScript nativo dentro de `fronten/`.

## Convenciones
- Mantén los nombres de paquetes en español existentes (`controlador`, `modelo`, `repositorio`, `servicio`).
- Roles persistidos y autoridades usan los nombres completos `ROLE_USER`, `ROLE_TECNICO` y `ROLE_ADMIN`.
- El autor de las incidencias siempre sale de la identidad autenticada. No confíes en ids de autor recibidos en JSON.
- Toda nueva ruta protegida debe aplicar permisos en backend; la interfaz solo mejora la experiencia, no sustituye autorización.
- Valida los roles solicitados y nunca devuelvas contraseñas ni hashes en respuestas.
- No guardes secretos ni credenciales reales en el repositorio.

## Restricciones académicas
- La tarea pide tecnologías trabajadas en clase. Antes de incorporar bibliotecas, técnicas avanzadas o frameworks adicionales, comprueba que se han visto en clase y documenta brevemente su propósito y uso si se incorporan.
- Prefiere construcciones sencillas de Java y JavaScript que el alumno pueda explicar.
- No inventes prompts de IA, resultados de pruebas ni enlaces de entrega en la documentación.
