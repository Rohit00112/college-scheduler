# College Scheduler — Slice 2: Academic Resources — Design Spec

**Date:** 2026-05-11
**Status:** Draft
**Owner:** Antigravity
**Slice:** 2 of 5 (Foundation [Done] → Resources → Scheduling → UI → Reports)

## 1. Objective

Implement the core academic domain model. This slice provides the "building blocks" for the scheduling engine:
- Organizations: Departments, Programs.
- Groups: Academic Levels, Cohorts.
- Resources: Faculty, Rooms.
- Curriculum: Modules (Courses).
- Temporal: Timeslots.

## 2. Data Model (PostgreSQL)

### 2.1 Organizations & Groups
```sql
CREATE TABLE departments (
  id   SERIAL PRIMARY KEY,
  name VARCHAR(100) UNIQUE NOT NULL,
  code VARCHAR(10) UNIQUE NOT NULL
);

CREATE TABLE programs (
  id            SERIAL PRIMARY KEY,
  department_id INTEGER NOT NULL REFERENCES departments(id),
  name          VARCHAR(120) NOT NULL,
  code          VARCHAR(10) UNIQUE NOT NULL,
  active        BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE academic_levels (
  id         SERIAL PRIMARY KEY,
  program_id INTEGER NOT NULL REFERENCES programs(id),
  level_code VARCHAR(10) NOT NULL, -- e.g., 'L1', 'L2'
  year_no    SMALLINT NOT NULL,    -- e.g., 1, 2, 3
  UNIQUE(program_id, level_code)
);

CREATE TABLE cohorts (
  id            SERIAL PRIMARY KEY,
  program_id    INTEGER NOT NULL REFERENCES programs(id),
  level_id      INTEGER NOT NULL REFERENCES academic_levels(id),
  group_code    VARCHAR(10) NOT NULL, -- e.g., 'C1', 'C2'
  display_code  VARCHAR(20) UNIQUE NOT NULL, -- e.g., 'L1C1'
  capacity      INTEGER NOT NULL DEFAULT 30,
  active        BOOLEAN NOT NULL DEFAULT TRUE
);
```

### 2.2 Resources
```sql
CREATE TABLE faculty (
  id            SERIAL PRIMARY KEY,
  user_id       BIGINT UNIQUE NOT NULL REFERENCES users(id),
  department_id INTEGER NOT NULL REFERENCES departments(id),
  max_hours     SMALLINT NOT NULL DEFAULT 20,
  active        BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE rooms (
  id         SERIAL PRIMARY KEY,
  room_code  VARCHAR(20) UNIQUE NOT NULL,
  room_name  VARCHAR(60),
  room_type  VARCHAR(20) NOT NULL, -- LECTURE, LAB, TUTORIAL
  capacity   INTEGER NOT NULL,
  building   VARCHAR(60),
  active     BOOLEAN NOT NULL DEFAULT TRUE
);
```

### 2.3 Curriculum & Time
```sql
CREATE TABLE modules (
  id            SERIAL PRIMARY KEY,
  department_id INTEGER NOT NULL REFERENCES departments(id),
  code          VARCHAR(20) UNIQUE NOT NULL,
  title         VARCHAR(120) NOT NULL,
  credit_hours  SMALLINT NOT NULL,
  active        BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE timeslots (
  id           SERIAL PRIMARY KEY,
  day_of_week  SMALLINT NOT NULL, -- 1 (Mon) to 7 (Sun)
  start_time   TIME NOT NULL,
  end_time     TIME NOT NULL,
  UNIQUE(day_of_week, start_time, end_time)
);
```

## 3. REST API Surface

All endpoints require at least `SCHEDULER` role unless noted.

### 3.1 Departments & Programs
- `GET    /api/v1/departments`
- `POST   /api/v1/departments`
- `GET    /api/v1/programs` (filterable by dept)
- `POST   /api/v1/programs`

### 3.2 Cohorts
- `GET    /api/v1/cohorts` (filterable by program/level)
- `POST   /api/v1/cohorts`
- `PATCH  /api/v1/cohorts/{id}`

### 3.3 Faculty & Rooms
- `GET    /api/v1/faculty` (includes User details)
- `POST   /api/v1/faculty` (links an existing User with FACULTY role)
- `GET    /api/v1/rooms`
- `POST   /api/v1/rooms`

### 3.4 Modules & Timeslots
- `GET    /api/v1/modules`
- `POST   /api/v1/modules`
- `GET    /api/v1/timeslots`
- `POST   /api/v1/timeslots` (admin/scheduler only)

## 4. Business Rules

1. **Hierarchy Integrity**: A Cohort must belong to an Academic Level, which in turn must belong to a Program.
2. **Faculty Linking**: When creating Faculty, the system must verify the `user_id` exists and has the `FACULTY` role.
3. **Timeslot Validation**: `start_time` must be before `end_time`.
4. **Display Codes**: Cohort `display_code` is automatically generated (e.g., Level Code + Group Code).

## 5. Implementation Strategy

- Use `academic` package for most entities.
- Keep `faculty` logic near `user` but in its own feature slice if it grows complex. For now, group under `academic`.
- Use MapStruct for all DTO conversions.
- Integration tests using `IntegrationTestBase` (Testcontainers).
