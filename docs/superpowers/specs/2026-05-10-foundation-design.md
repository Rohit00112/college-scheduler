# College Scheduler — Slice 1: Foundation — Design Spec

**Date:** 2026-05-10
**Status:** Draft (pending user review)
**Owner:** Sujan Subedi
**Slice:** 1 of 5 (Foundation → Resources → Scheduling → UI → Reports)

## 1. Objective

First slice of a College Schedule Management System. Delivers a deployable Spring Boot service with:

1. Project skeleton (Maven, Java 21, Spring Boot 3.4).
2. PostgreSQL 16 + Flyway migrations.
3. JWT auth (access + rotating refresh) with admin-only user management.
4. RBAC with five seeded roles (`SUPER_ADMIN`, `SCHEDULER`, `FACULTY`, `HOD`, `STUDENT`).
5. Cross-cutting: global error handling (RFC 7807 problem+json), DTO/MapStruct conventions, OpenAPI/Swagger, `/actuator/health`.
6. Dockerfile + docker-compose + GitHub Actions CI.

Out of scope this slice: scheduling, academic resources (programs/cohorts/modules/etc.), frontend, reporting. Each gets its own spec.

## 2. Tech stack (locked)

- Java 21 LTS + Spring Boot 3.4
- Build: Maven (wrapper checked in)
- DB: PostgreSQL 16 + Flyway
- ORM: Spring Data JPA + Hibernate 6
- Security: Spring Security 6 + jjwt 0.12
- DTOs: MapStruct
- Validation: Jakarta Bean Validation (Hibernate Validator)
- Docs: springdoc-openapi 2.x
- Tests: JUnit 5 + AssertJ + MockMvc + Testcontainers (Postgres 16)
- Lint: spotless (google-java-format) + checkstyle
- Container: Distroless `java21-debian12:nonroot`
- CI: GitHub Actions

## 3. Architecture

Single stateless Spring Boot service. Feature-sliced packages.

```
[Client] --HTTPS--> [Spring Boot :8080]
                       │
                       ├─ JwtAuthFilter (stateless, no session)
                       ├─ Controllers → Services → Repositories
                       └─ JPA → Postgres :5432
```

Boundaries:
- `auth` — login/refresh/logout, JWT issue + verify, refresh-token table.
- `user` — User + Role entities, admin user CRUD, role assignment, password reset.
- `common` — security config, error handler, OpenAPI, base DTOs, validators.

## 4. Data model

Migrations: `src/main/resources/db/migration/`.

```sql
-- V0__extensions.sql
CREATE EXTENSION IF NOT EXISTS citext;

-- V1__init.sql
CREATE TABLE users (
  id            BIGSERIAL PRIMARY KEY,
  email         CITEXT UNIQUE NOT NULL,
  password_hash VARCHAR(72) NOT NULL,
  full_name     VARCHAR(120) NOT NULL,
  active        BOOLEAN NOT NULL DEFAULT TRUE,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE roles (
  id   SMALLSERIAL PRIMARY KEY,
  code VARCHAR(32) UNIQUE NOT NULL
);

CREATE TABLE user_roles (
  user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role_id SMALLINT NOT NULL REFERENCES roles(id),
  PRIMARY KEY (user_id, role_id)
);

CREATE TABLE refresh_tokens (
  id         BIGSERIAL PRIMARY KEY,
  user_id    BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  token_hash CHAR(64) UNIQUE NOT NULL,            -- SHA-256 hex of opaque token
  expires_at TIMESTAMPTZ NOT NULL,
  revoked_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  user_agent VARCHAR(255),
  ip         INET
);
CREATE INDEX idx_refresh_user    ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_expires ON refresh_tokens(expires_at);

-- V2__seed_roles_and_admin.sql
INSERT INTO roles(code) VALUES
 ('SUPER_ADMIN'),('SCHEDULER'),('FACULTY'),('HOD'),('STUDENT');

INSERT INTO users(email, password_hash, full_name)
VALUES (${admin.email}, ${admin.password.hash}, 'Super Admin');

INSERT INTO user_roles(user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = ${admin.email} AND r.code = 'SUPER_ADMIN';
```

Flyway placeholders `${admin.email}` and `${admin.password.hash}` are resolved from `spring.flyway.placeholders.*` in `application.yml`. Hash is BCrypt-12 supplied via env on first boot. No plaintext in migrations.

V2 runs exactly once (versioned migration). To rotate the admin password later, an operator uses `POST /users/{id}/password` as super-admin — never edit V2. To bootstrap into a fresh DB with a different admin email, drop the volume and re-run with new env vars.

## 5. REST API

All endpoints under `/api/v1`. Bodies JSON. Errors as `application/problem+json`.

```
POST   /auth/login            {email,password}    → 200 {accessToken, refreshToken, expiresIn}
POST   /auth/refresh          {refreshToken}      → 200 {accessToken, refreshToken, expiresIn}
POST   /auth/logout           {refreshToken}      → 204
POST   /auth/logout-all                           → 204  (auth required)
GET    /auth/me                                   → 200 MeResponse

POST   /users                 CreateUserRequest   → 201 UserResponse        [SUPER_ADMIN]
GET    /users?page=&size=&q=                      → 200 Page<UserResponse>  [SUPER_ADMIN]
GET    /users/{id}                                → 200 UserResponse        [SUPER_ADMIN]
PATCH  /users/{id}            UpdateUserRequest   → 200 UserResponse        [SUPER_ADMIN]
POST   /users/{id}/roles      {roles:[...]}       → 200 UserResponse        [SUPER_ADMIN]
POST   /users/{id}/password   {newPassword}       → 204                     [SUPER_ADMIN]
DELETE /users/{id}                                → 204 (sets active=false) [SUPER_ADMIN]

GET    /actuator/health                           → 200
GET    /v3/api-docs, /swagger-ui.html             → OpenAPI
```

### Auth flow
1. Login: verify BCrypt; issue access JWT (HS256, 15min, claims `sub=userId, roles, iat, exp, iss=scheduler`) and opaque refresh (32-byte CSPRNG, base64url). Store SHA-256 hex of refresh in `refresh_tokens`.
2. Refresh: look up by hash. If found AND `revoked_at IS NULL` AND `expires_at > now()` → rotate: set `revoked_at = now()` on old row, insert new row, return new pair. Reuse of revoked → 401.
3. `JwtAuthFilter` runs before `UsernamePasswordAuthenticationFilter`. Reads `Authorization: Bearer ...`, validates, populates `SecurityContext` with `UserPrincipal{id, email, roles}`.
4. `@PreAuthorize("hasRole('SUPER_ADMIN')")` on user-mgmt endpoints. `@EnableMethodSecurity`.

## 6. Security config

- Stateless session policy. CSRF disabled (no cookies).
- CORS: dev allows `http://localhost:4200`; prod from env-driven list.
- Public paths: `/api/v1/auth/login`, `/api/v1/auth/refresh`, `/actuator/health`, `/v3/api-docs/**`, `/swagger-ui/**`.
- All other paths require authentication.
- `BCryptPasswordEncoder(strength=12)`.
- JWT secret from `APP_JWT_SECRET` env var. ≥256 bits. Boot fails fast in `prod` profile if missing/weak.
- Login error message generic (`401 invalid_credentials`) for wrong password vs unknown email vs inactive user — no enumeration.
- Password policy: min 10 chars, at least one letter + one digit. Custom `@StrongPassword` validator. Enforced on create + admin reset.
- Rate limiting, account lockout, audit log, password reset email, MFA: deferred (slice 5).

## 7. Error handling + DTOs

`@RestControllerAdvice GlobalExceptionHandler`:

| Exception | HTTP | code |
|---|---|---|
| `MethodArgumentNotValidException` | 400 | `validation_failed` |
| `ConstraintViolationException`    | 400 | `validation_failed` |
| `BadCredentialsException`         | 401 | `invalid_credentials` |
| `AccessDeniedException`           | 403 | `forbidden` |
| `EntityNotFoundException`         | 404 | `not_found` |
| `DataIntegrityViolationException` | 409 | `conflict` |
| `Exception` (fallback)            | 500 | `internal_error` |

Body (RFC 7807 + extensions):
```json
{
  "type":"about:blank",
  "title":"Validation Failed",
  "status":400,
  "code":"validation_failed",
  "traceId":"...",
  "errors":[{"field":"email","msg":"must be a well-formed email"}]
}
```

DTO conventions:
- `*Request` (input, validated) and `*Response` (output) per use case.
- Entities never returned from controllers.
- MapStruct mappers in feature packages.
- `password_hash` never serialized.
- `PageResponse<T>` standard wrapper for paginated lists.

## 8. Project layout

```
college-scheduler/
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/
├── Dockerfile
├── docker-compose.yml
├── .github/workflows/ci.yml
├── README.md
├── docs/superpowers/specs/2026-05-10-foundation-design.md
├── src/main/java/com/scheduler/
│   ├── SchedulerApp.java
│   ├── common/
│   │   ├── config/   SecurityConfig, OpenApiConfig, CorsConfig
│   │   ├── error/    GlobalExceptionHandler, ApiError, ProblemDetailFactory
│   │   ├── security/ JwtAuthFilter, JwtService, UserPrincipal, CurrentUser
│   │   └── web/      PageResponse, StrongPassword (validator), StrongPasswordValidator
│   ├── auth/
│   │   ├── AuthController, AuthService, RefreshTokenService
│   │   ├── dto/      LoginRequest, RefreshRequest, TokenResponse, MeResponse
│   │   ├── entity/   RefreshToken
│   │   └── repo/     RefreshTokenRepository
│   └── user/
│       ├── UserController, UserService
│       ├── dto/      CreateUserRequest, UpdateUserRequest, UserResponse,
│       │             AssignRolesRequest, ResetPasswordRequest
│       ├── entity/   User, Role
│       ├── mapper/   UserMapper (MapStruct)
│       └── repo/     UserRepository, RoleRepository
├── src/main/resources/
│   ├── application.yml
│   ├── application-dev.yml
│   ├── application-prod.yml
│   └── db/migration/
│       ├── V0__extensions.sql
│       ├── V1__init.sql
│       └── V2__seed_roles_and_admin.sql
└── src/test/java/com/scheduler/
    ├── auth/AuthFlowIT.java
    ├── auth/JwtServiceTest.java
    ├── user/UserAdminIT.java
    ├── common/GlobalExceptionHandlerTest.java
    └── support/PostgresTestContainer.java
```

### Config keys (`application.yml`)
```yaml
app:
  jwt:
    secret: ${APP_JWT_SECRET}
    access-ttl: PT15M
    refresh-ttl: P7D
    issuer: scheduler
  cors:
    allowed-origins: ${APP_CORS_ALLOWED_ORIGINS:http://localhost:4200}
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
  jpa:
    hibernate.ddl-auto: validate
    open-in-view: false
  flyway:
    enabled: true
    baseline-on-migrate: false
    placeholders:
      admin.email: ${BOOTSTRAP_ADMIN_EMAIL:admin@local}
      admin.password.hash: ${BOOTSTRAP_ADMIN_PASSWORD_HASH}
springdoc:
  swagger-ui.path: /swagger-ui.html
```

`prod` profile asserts `APP_JWT_SECRET` ≥ 32 bytes at boot via an `@Configuration` validator; missing/short → `IllegalStateException` and process exits non-zero. `BOOTSTRAP_ADMIN_PASSWORD_HASH` is required only when V2 has not yet been applied (fresh DB); after V2 has run, the placeholder value is unused on subsequent boots.

## 9. Testing strategy

- JUnit 5, AssertJ, MockMvc, Spring Boot Test.
- Testcontainers Postgres 16. One container per test class (`@Container static`), reused across methods. Flyway runs against it.
- `@SpringBootTest(webEnvironment = RANDOM_PORT)` for integration tests; `@WebMvcTest` for controller-only slices.

### Required tests (slice 1)

`AuthFlowIT`:
- login happy path
- login wrong password → 401 invalid_credentials
- login unknown email → 401 invalid_credentials (same message)
- login inactive user → 401
- login missing fields → 400 validation_failed
- refresh happy path (rotation: new pair returned, old revoked)
- reuse of revoked refresh → 401
- expired refresh → 401
- logout revokes one refresh
- logout-all revokes all user's refreshes

`UserAdminIT`:
- super-admin: create / list (paginated, `q` search by email/name) / get / patch / soft-delete / reset password / assign roles
- non-admin caller → 403
- duplicate email → 409 conflict
- weak password on create → 400 validation_failed
- assign unknown role code → 400

`JwtServiceTest`:
- sign + verify round trip
- expired token rejected
- tampered signature rejected
- wrong secret rejected
- missing required claim rejected

`GlobalExceptionHandlerTest`:
- shape verification per mapped exception (status, code, problem+json content type, traceId present).

Coverage target: ≥80% line on `auth`, `user`, `common`.

## 10. CI + Docker

`.github/workflows/ci.yml`:
- Triggers: PR + push to `main`.
- Job `build`: Ubuntu, JDK 21, Maven cache, run `./mvnw -B verify`. Testcontainers uses host Docker.
- Job `lint`: `./mvnw spotless:check checkstyle:check`.

`Dockerfile` (multi-stage):
```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /b
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

FROM gcr.io/distroless/java21-debian12:nonroot
COPY --from=build /b/target/*.jar /app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
```

`docker-compose.yml`:
- `postgres:16-alpine` with healthcheck (`pg_isready`)
- `app` depends_on postgres healthy, env wired (`DB_URL`, `APP_JWT_SECRET`, `BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_PASSWORD_HASH`)
- named volume for postgres data

## 11. Acceptance criteria

1. `docker compose up` boots app + Postgres; Flyway migrations apply; super-admin user exists.
2. `POST /api/v1/auth/login` with seeded admin returns access + refresh tokens.
3. Refresh rotation works; reusing previous refresh yields 401.
4. Non-admin caller to `POST /users` yields 403.
5. Swagger UI reachable at `/swagger-ui.html`.
6. CI green on `main`: build + integration tests + lint.
7. ≥80% line coverage on `auth`, `user`, `common`.

## 12. Out of scope (deferred)

- Account lockout / brute-force protection
- Rate limiting (bucket4j)
- Audit log
- Password reset email flow / MFA / OAuth / SSO
- Self-registration
- Password expiry
- Programs, cohorts, modules, faculty, rooms, timeslots (slice 2)
- Schedule sessions + conflict engine (slice 3)
- Angular frontend (slice 4)
- Workload reports, draft/publish versioning, exports (slice 5)

## 13. Architectural rules

DO:
- Keep features isolated (`auth`, `user` know nothing of each other beyond `User` lookups via repo).
- Use DTOs at controller boundary; never expose entities.
- Validate at controller layer with Bean Validation; service trusts inputs.
- Keep migrations append-only; never edit applied versions.

DO NOT:
- Put business logic in controllers.
- Read `password_hash` outside `auth`/`user` services.
- Issue JWTs anywhere except `JwtService`.
- Store plaintext secrets in code or migrations.
