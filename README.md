# API de incidencias del centro

Aplicación de gestión de averías y problemas del centro. El backend usa Spring Boot, Spring Security, JWT firmado y MySQL. El frontend es HTML, CSS y JavaScript sin framework y está en `fronten/`.

## Funcionalidades

- Registro público con rol inicial `ROLE_USER`; las contraseñas se guardan con BCrypt.
- Login que devuelve un JWT con id del usuario (`sub`), roles, emisor, fechas de emisión y caducidad y el claim no sensible `tipo`.
- Incidencias con título, descripción, fecha, estado y autor. El servidor asigna fecha, estado inicial y autor autenticado.
- Usuarios consultan las propias incidencias; técnicos y administradores pueden consultar todas y cambiar estados; solo administradores pueden borrar incidencias y gestionar roles.
- El frontend guarda el token en `localStorage`, lo envía como Bearer y presenta errores HTTP.

## Requisitos

- JDK 25 (según `build.gradle`), Gradle Wrapper incluido y MySQL.
- Una base de datos accesible con el nombre `tarea_02`.

## Configurar y ejecutar

1. Exporta la configuración local de MySQL y JWT en la terminal desde la que arrancarás Spring Boot. No se guardan contraseñas en el repositorio:

   ```bash
   export DB_USERNAME='tu_usuario_mysql'
   export DB_PASSWORD='tu_contraseña_mysql'
   export JWT_SECRET="$(openssl rand -base64 32)"
   ```

   Puedes definir `DB_URL` si tu servidor MySQL no está en `localhost:3306/tarea_02`. Conserva el mismo `JWT_SECRET` entre reinicios si quieres que los tokens emitidos sigan siendo válidos.
2. Arranca el backend desde la raíz:

   ```bash
   ./gradlew bootRun
   ```

3. En otra terminal sirve el frontend: `python3 -m http.server 5500 --directory fronten`. Abre `http://localhost:5500`. La API está configurada en `http://localhost:8080`; cambia `API` en `fronten/app.js` si usas otro host. El backend permite CORS desde esos dos orígenes locales.

El esquema se crea/actualiza con Hibernate (`spring.jpa.hibernate.ddl-auto=update`). Para crear el primer administrador, registra una cuenta y actualiza su columna `roles` en la base de desarrollo a `ROLE_ADMIN`. Después inicia sesión como admin y asigna `ROLE_TECNICO` al usuario correspondiente desde el panel.

## API principal

Todos los endpoints salvo registro y login requieren `Authorization: Bearer <JWT>`.

| Método y ruta | Permiso | Uso |
|---|---|---|
| `POST /auth/register` | Público | Alta; JSON: `nombre`, `email`, `password`, `n_aula`, `n_equipo`. El rol no se recibe del cliente. |
| `POST /auth/login` | Público | Login; devuelve `{ "token": "..." }`. |
| `GET /incidencias` | Cualquier usuario autenticado | Incidencias propias para USER; todas para TECNICO/ADMIN. |
| `GET /incidencias/{id}` | Cualquier autenticado | Una incidencia. USER recibe 404 si no es suya; TECNICO/ADMIN pueden verla. |
| `GET /incidencias/all` | TECNICO, ADMIN | Listado completo. |
| `POST /incidencias` | Cualquier autenticado | Crear; el DTO solo acepta `titulo` y `descripcion`, y el servidor asigna id, autor, fecha y estado inicial. |
| `PUT /incidencias/{id}` | TECNICO, ADMIN | Cambiar estado. Enviar `{ "estado": "ABIERTA" }`, `{ "estado": "EN_PROCESO" }` o `{ "estado": "RESUELTA" }`. |
| `DELETE /incidencias/{id}` | ADMIN | Eliminar. |
| `GET /auth/user` | ADMIN | Listar usuarios. |
| `PUT /auth/user-role/{id}` | ADMIN | Cambiar rol; JSON: `{ "rol": "ROLE_TECNICO" }` (también admite USER o ADMIN). |

Las respuestas de autorización distinguen 401 (sin token válido o autenticación fallida) y 403 (identidad válida sin permisos). En un acceso directo a una incidencia ajena el backend devuelve 404 para no revelar si existe.

## Comprobación manual sugerida

Registra dos usuarios, inicia sesión como cada uno y crea incidencias diferentes. Comprueba que un USER no ve en el listado la ajena y que consultar su id directamente tampoco la devuelve. Promueve una cuenta a ADMIN directamente en la base de datos local; desde su panel asigna TECNICO a otra cuenta. Verifica como técnico el listado completo y el cambio de estado, como USER que el cambio está prohibido, y como ADMIN el borrado y gestión de usuarios. Sin token una ruta protegida debe responder 401; una operación sin rol suficiente debe responder 403.

## IA utilizada

Se utilizó **OpenAI Codex**, una herramienta de desarrollo basada en IA integrada en la vista de agentes de **IntelliJ IDEA**. Se interactuó con ella mediante instrucciones en lenguaje natural; Codex puede revisar y editar los archivos del proyecto dentro del IDE.

El prompt real sobre `Authentication` fue:

> Puedes explicarme lo q es la clase atorithation?

`Authentication` es una interfaz de Spring Security que representa la identidad autenticada de una petición y sus permisos. En `AuthController.login`, el `AuthenticationManager` recibe un `UsernamePasswordAuthenticationToken` con el email y la contraseña; si son válidos, devuelve un `Authentication` cuyo principal es el usuario cargado y cuyas autoridades contienen su rol. En las rutas protegidas, Spring Security valida el JWT y crea la autenticación de esa petición. El controlador puede recibirla como parámetro: en `IncidenciaController.create`, `authentication.getName()` obtiene el `sub` del token (el id del usuario), que el servicio usa para asignar el autor. Así, el cliente no decide quién creó la incidencia.

No hay que confundir **autenticación** (comprobar quién eres, normalmente 401 si falla) con **autorización** (comprobar qué puedes hacer, normalmente 403 si te falta permiso).

### Bibliotecas y técnicas que conviene poder explicar

Estas descripciones resumen dónde se usan en este proyecto. Contrástalas con el temario de clase; si alguna tecnología no se ha visto, estudia y explica su propósito y el flujo que sigue antes de presentar el proyecto.

- **Spring Security:** configura rutas públicas y protegidas, crea autenticación sin sesión y aplica roles mediante `SecurityConfig` y `@PreAuthorize`.
- **`UserDetails` de Spring Security:** `AuthUser` implementa esta interfaz para que Spring Security lea el email, la contraseña cifrada y las autoridades del usuario al autenticar el login. `getAuthorities()` convierte los roles guardados en autoridades que se comparan con reglas como `hasRole('ADMIN')`.
- **JWT y JJWT:** `JwtService` firma el token con la clave configurada; el token lleva el id en `sub`, roles, caducidad y el claim `tipo`. Spring Security, con el decodificador Nimbus configurado, verifica firma, emisor y caducidad al recibirlo.
- **BCrypt:** `BCryptPasswordEncoder` transforma la contraseña antes de guardarla y permite comprobarla durante el login sin almacenar la contraseña original.
- **Spring Data JPA e Hibernate:** las entidades representan tablas y los repositorios consultan y guardan usuarios e incidencias. `findByUsuarioId` obtiene incidencias del usuario autenticado.
- **Jakarta Bean Validation:** anotaciones como `@NotBlank`, `@Email`, `@Size` y `@Positive` validan los datos de registro cuando el controlador usa `@Valid`.
- **Lombok:** anotaciones de `Incidencia` generan métodos y constructores durante la compilación, reduciendo código repetitivo.
- **DTO principales:** `IncidenciaRequest` recibe título y descripción al crear incidencias; `IncidenciaResponse` define los datos de incidencia que devuelve la API. `LoginRequest` y `RegisterRequest` reciben los datos de inicio de sesión y registro, separados de las entidades de base de datos.
- **JavaScript Fetch y `localStorage`:** el frontend llama a la API con `fetch`, guarda el JWT en el navegador y lo envía como cabecera `Authorization: Bearer`.

## Decisiones y límites detectados

- Se usa JWT stateless: roles y usuario se incluyen en el token. Si un administrador cambia el rol, un JWT ya emitido mantiene los permisos anteriores hasta caducar o hasta que el usuario vuelva a iniciar sesión. Es simple y no requiere consultar la base de datos en cada petición.
- Para aplicar cambios al instante podría consultarse el rol actual del usuario en cada petición (revocación inmediata, a cambio de consultas y acoplamiento a la base de datos); usar una versión de permisos en token y base de datos (menos datos, pero también necesita validar versión); o mantener una lista de revocación de tokens hasta su expiración (control preciso, con memoria compartida/limpieza y complejidad en varias instancias). Para esta aplicación educativa elegiría validar una versión de permisos por usuario, porque permite invalidar tokens de un usuario sin almacenar cada JWT, aunque añade una consulta o caché invalidable por petición.
- La clave JWT no tiene valor predeterminado deliberadamente: si falta `JWT_SECRET`, la aplicación no debe arrancar con una clave insegura.
- El endpoint de creación recibía inicialmente la entidad JPA completa. Se cambió a `IncidenciaRequest`, que no admite id, autor, estado ni fecha; el servicio construye una entidad nueva y toma el autor del JWT. Esto evita que un POST con un id existente se interprete como una actualización. Las respuestas ahora usan DTOs para no serializar entidades JPA directamente.
- El proyecto incluye un test de carga de contexto, pero aún falta una batería de pruebas de integración de permisos y una ejecución demostrada del flujo completo. No se pudo ejecutar Gradle en este entorno: el wrapper no pudo descargar su distribución por la restricción de red. El cambio de rol surte efecto en tokens nuevos, no en uno ya vigente.
- Las credenciales de MySQL y la clave JWT se leen de variables de entorno; `DB_URL` puede cambiar la URL local predeterminada.

## AGENTS.md

El archivo [`AGENTS.md`](AGENTS.md) recoge las tecnologías y convenciones que deben respetarse al continuar el proyecto, incluidas las restricciones académicas sobre bibliotecas y código visto en clase.

## Parte para ponerla en un servidor


