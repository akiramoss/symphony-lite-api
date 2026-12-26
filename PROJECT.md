# Symphony

Symphony es una aplicación para músicos. Este repo tiene su API backend y su web.

## Repositorio

- Repo: `akiramoss/symphony-lite-api`
- Rama principal: `master`

## Decisiones delegadas (A3)

- Producto: el desarrollador delega las decisiones de producto (alcance de cada funcionalidad, tipos, niveles, flujos) mientras se construye la beta.

## Stack

- Java 17, Spring Boot 4.0.5 (Web MVC, Data JPA, Validation, Security con resource server JWT), Lombok.
- PostgreSQL 18 (en local, con `docker-compose.yml`). El esquema lo cambian solo las migraciones de Flyway (`src/main/resources/db/migration`, DEC-DB-001); Hibernate solo lo valida.
- Configuración secreta (credenciales) por variables de entorno; en local, desde un `.env` que no se commitea (plantilla en `.env.example`).
- Maven con el wrapper del repo (`./mvnw`; en Windows, `.\mvnw`).
- Tests: JUnit 5, Spring Boot Test y Testcontainers, que arranca un PostgreSQL 18 propio para la suite.
- Web (`web/`): React 19, React Router 7, TypeScript y Vite, sin librería de componentes; estilo «Partitura» con Fraunces y Source Sans 3 (`@fontsource-variable`); las animaciones respetan `prefers-reduced-motion`. En `docker compose` la sirve nginx, que también pasa `/api` a la API.
- CI: GitHub Actions (`.github/workflows/ci.yml`) ejecuta en cada PR y en cada push a `master` la suite, la compilación de la web y una prueba de humo de punta a punta (`scripts/smoke.sh`) contra `docker compose`, a través de nginx y contra la API sola sirviendo la web.
- Despliegue: Render, plan gratuito, con el Blueprint `render.yaml` (DEC-OPS-001). Cada push a `master` despliega de nuevo cuando su CI pasa: el CI llama al Deploy Hook de Render (secreto `RENDER_DEPLOY_HOOK`).

## Comandos

| Para | Comando |
| :-- | :-- |
| Comprobar el toolchain | `java -version` muestra 17 o superior, `node --version` 22 o superior y `docker info` termina sin error (Docker en marcha) |
| Suite completa (no necesita `docker compose`) | `./mvnw -B clean verify` y `npm --prefix web ci && npm --prefix web run build` |
| Arrancar la beta entera (web en http://localhost:3000) | `docker compose up -d --build` |
| Prueba de humo contra la beta arrancada | `./scripts/smoke.sh http://localhost:3000` |
| Preparar la configuración local (una vez) | copiar `.env.example` a `.env`, cambiar `DB_PASSWORD` y poner un `JWT_SECRET` aleatorio |
| Desarrollar la API (puerto 8080) | `docker compose up -d db` y después `./mvnw spring-boot:run` |
| Desarrollar la web (puerto 5173, pasa `/api` a 8080) | `npm --prefix web run dev` |

## Idiomas

- En español: requisitos, ADR, glosario, visión, ideas, este fichero, commits (asunto y cuerpo), issues y PR.
- En inglés: el README, identificadores de código, rutas y claves de la API, nombres de tabla y columna, nombres de fichero y códigos de dominio.

## Dónde vive cada cosa

| Qué | Dónde |
| :-- | :-- |
| Visión | `docs/vision.md` |
| Requisitos, un fichero por dominio | `docs/requirements/<dominio>.md` |
| ADR | `docs/adr/DEC-<DOM>-<NNN>-<titulo>.md` |
| Glosario | `docs/glossary.md` |
| Backlog de ideas | `docs/ideas/unrefined/` y `docs/ideas/refined/` |
| Migraciones de la base (DEC-DB-001) | `src/main/resources/db/migration/V<n>__<descripcion>.sql` |
| Constantes ajustables (C7) | `src/main/resources/application.yml`, bajo la clave `symphony` |

## Arquitectura

La web (`web/src`) solo conoce la API por HTTP en `/api` (`web/src/api.ts`), nunca el código del backend; los textos en español de los valores del catálogo viven en `web/src/labels.ts`. La imagen de la API incluye la web compilada y la sirve con `config/WebConfig` cuando no hay nginx delante (DEC-OPS-001).

API: paquete raíz `com.symphony.symphony_lite_api`, por capas:

- `controller/` recibe las peticiones HTTP, delega en `service/` y devuelve DTOs.
- `service/` tiene la lógica de negocio y conoce `repository/`, `model/`, `dto/`, `projection/` y `exception/`.
- `repository/` son los repositorios de Spring Data JPA; las consultas de analytics devuelven interfaces de `projection/` y los filtros de búsqueda son `Specification` (`SpaceSpecifications`).
- `model/` son las entidades JPA y los enums del catálogo (`Instrument`, `SkillLevel`, `Genre`, `SpaceType`), y no conoce ninguna otra capa. Las reglas de un space o de un usuario viven en su entidad (`Space.hasPositionFor`, `User.levelOf`).
- `config/` declara beans de infraestructura: el `Clock` del que leen la hora los servicios y la seguridad (`SecurityConfig`: rutas públicas, JWT y BCrypt, DEC-AUTH-001).
- `exception/` tiene `ApiException`, sus subclases y `GlobalExceptionHandler`, que convierte las excepciones en un `ErrorResponse` de `dto/`.

## Convenciones de código

- Inyección por constructor con `@RequiredArgsConstructor`.
- Las entidades definen la igualdad por id con getters (`User.equals`), porque pueden llegar como proxies de Hibernate.
- Los métodos de servicio que devuelven DTOs con colecciones van en `@Transactional`; las colecciones se cargan por lotes (`default_batch_fetch_size`).
- La API recibe y devuelve DTOs, nunca entidades.
- El usuario de una petición sale del token con `@CurrentUserId`; ninguna ruta ni cuerpo lleva ids de usuario.
- Cada acción de un usuario sobre un space se guarda como una `Interaction` con un valor de `InteractionType`, no en una tabla nueva.
- Las consultas de analytics agregan en JPQL y devuelven proyecciones (ni `Object[]` ni bucles N+1 en los servicios).
- Los errores de negocio lanzan una subclase de `ApiException` (`NotFoundException`, `ConflictException`), que fija el código HTTP.
- Las peticiones se validan en el controlador con Bean Validation (`@Valid` en el cuerpo, restricciones en los parámetros), sin `@Validated` en la clase.
