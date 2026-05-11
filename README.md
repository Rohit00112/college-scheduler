# College Scheduler

Spring Boot 3.4 / Java 21 backend for a College Schedule Management System.

This repo currently contains **slice 1 (foundation)**:

- JWT auth (access + rotating refresh)
- 5-role RBAC (`SUPER_ADMIN`, `SCHEDULER`, `FACULTY`, `HOD`, `STUDENT`)
- Admin-only user CRUD
- PostgreSQL 16 + Flyway migrations
- RFC 7807 error responses
- OpenAPI / Swagger UI
- Dockerfile + docker-compose + CI

Spec: `docs/superpowers/specs/2026-05-10-foundation-design.md`
Plan: `docs/superpowers/plans/2026-05-10-foundation.md`

## Run locally

```bash
cp .env.example .env
# edit .env — generate APP_JWT_SECRET and BOOTSTRAP_ADMIN_PASSWORD_HASH (BCrypt-12)
docker compose up -d --build
```

- App: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Health: <http://localhost:8080/actuator/health>

## Tests

```bash
./mvnw verify          # unit + integration (Testcontainers Postgres)
./mvnw spotless:apply  # format
```

## Endpoints (slice 1)

| Method | Path | Auth |
|---|---|---|
| POST | `/api/v1/auth/login` | public |
| POST | `/api/v1/auth/refresh` | public |
| POST | `/api/v1/auth/logout` | bearer |
| POST | `/api/v1/auth/logout-all` | bearer |
| GET  | `/api/v1/auth/me` | bearer |
| POST | `/api/v1/users` | SUPER_ADMIN |
| GET  | `/api/v1/users` | SUPER_ADMIN |
| GET  | `/api/v1/users/{id}` | SUPER_ADMIN |
| PATCH | `/api/v1/users/{id}` | SUPER_ADMIN |
| POST | `/api/v1/users/{id}/roles` | SUPER_ADMIN |
| POST | `/api/v1/users/{id}/password` | SUPER_ADMIN |
| DELETE | `/api/v1/users/{id}` | SUPER_ADMIN |

## Roadmap

| Slice | Focus |
|---|---|
| 1 (this) | Foundation — auth, RBAC, errors, infra |
| 2 | Academic Resources — programs, levels, cohorts, modules, faculty, rooms, timeslots |
| 3 | Scheduling Core — sessions + conflict engine |
| 4 | Frontend — Angular 17+ timetable UI |
| 5 | Workload + publish + reports + exports |
