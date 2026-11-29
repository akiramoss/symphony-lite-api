# Symphony Lite API

Backend API where users create and join "spaces". Every user action is stored as an
`Interaction` event (today: `JOIN`), which feeds analytics: top spaces (all time) and trending
spaces (recent time window). Focus: clean layering, event tracking, and efficient SQL analytics.

## Stack (as declared in `pom.xml`)
- Spring Boot 4.0.5 (`spring-boot-starter-webmvc`), Java 17 (`<java.version>`), Maven (wrapper `./mvnw`)
- Spring Data JPA, Bean Validation, Lombok
- MySQL 8 via Docker (`docker-compose.yml`), `ddl-auto=update`
- Tests: Spring Boot test starters (only a context-load test exists today)

## Structure (package `com.symphony.symphony_lite_api`, layered)
- `controller/` -> `UserController` (`/api/users`), `SpaceController` (`/api/spaces`), `HealthController` (`/api/health`)
- `service/` -> `UserService`, `SpaceService`, `InteractionService`
- `repository/` -> JPA repositories + `AnalyticsRepository` (JPQL aggregation queries)
- `projection/` -> `SpaceAnalyticsProjection`, `SpaceCountProjection` (interface projections for analytics results)
- `model/` -> entities `User`, `Space`, `Interaction`, enum `InteractionType`
- `dto/` -> `CreateUserRequest`, `CreateSpaceRequest`, `UserResponse`, `SpaceResponse`
- `exception/` -> `ApiException`, `UserAlreadyExistsException`, `GlobalExceptionHandler` (JSON map body)

## API
- `POST /api/users`
- `POST /api/spaces`, `POST /api/spaces/{spaceId}/join/{userId}`
- `GET /api/spaces/top`, `GET /api/spaces/trending?hours=24`
- `GET /api/health`

## Commands
- Database: `docker-compose up -d` (MySQL on port 3306, database `symphony`)
- Build and test: `./mvnw clean verify`  (Windows: `.\mvnw clean verify`)
- Run: `./mvnw spring-boot:run` (port 8080)

## Conventions
- Layered: controller -> service -> repository; constructor injection via `@RequiredArgsConstructor`.
- Request/response DTOs only; never expose entities.
- Every new user action is recorded as an `Interaction` with a new `InteractionType` value, not a new table.
- Analytics queries: aggregate in SQL/JPQL and return projections (no `Object[]`, no N+1 loops in services).
- Business errors -> throw `ApiException` (or a subclass); `GlobalExceptionHandler` builds the response.

## Known gaps (fix on their own branch, with a plan)
- README says Java 25 + H2, but `pom.xml` targets Java 17 and `application.yml` uses MySQL: align them.
- DB credentials are hard-coded in `application.yml`; move them to environment variables.
- Almost no tests: analytics queries and services need `@DataJpaTest` / unit tests.
- No authentication; `join/{userId}` trusts the user id in the path.

## Workflow
- New feature -> `feature-planning` skill (`docs/specs/`, `docs/architecture/`, `docs/adr/`) before code.
- One branch per change (`feature/`, `refactor/`, `critical/`, `docs/`) from `master`; Conventional Commits.
- Before saying "done": `./mvnw clean verify` green, then `code-reviewer`.
