-- V3__academic_schema.sql

-- 1. Organizations & Groups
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
  program_id INTEGER NOT NULL REFERENCES programs(id) ON DELETE CASCADE,
  level_code VARCHAR(10) NOT NULL,
  year_no    SMALLINT NOT NULL,
  UNIQUE(program_id, level_code)
);

CREATE TABLE cohorts (
  id            SERIAL PRIMARY KEY,
  program_id    INTEGER NOT NULL REFERENCES programs(id),
  level_id      INTEGER NOT NULL REFERENCES academic_levels(id) ON DELETE CASCADE,
  group_code    VARCHAR(10) NOT NULL,
  display_code  VARCHAR(20) UNIQUE NOT NULL, -- e.g., 'L1C1'
  capacity      INTEGER NOT NULL DEFAULT 30,
  active        BOOLEAN NOT NULL DEFAULT TRUE
);

-- 2. Resources (Faculty & Rooms)
CREATE TABLE faculty (
  id            SERIAL PRIMARY KEY,
  user_id       BIGINT UNIQUE NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  department_id INTEGER NOT NULL REFERENCES departments(id),
  max_hours     SMALLINT NOT NULL DEFAULT 20,
  active        BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE rooms (
  id         SERIAL PRIMARY KEY,
  room_code  VARCHAR(20) UNIQUE NOT NULL,
  room_name  VARCHAR(60),
  room_type  VARCHAR(20) NOT NULL, -- e.g., LECTURE, LAB, TUTORIAL
  capacity   INTEGER NOT NULL,
  building   VARCHAR(60),
  active     BOOLEAN NOT NULL DEFAULT TRUE
);

-- 3. Curriculum & Time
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

-- Indexes for performance
CREATE INDEX idx_programs_dept ON programs(department_id);
CREATE INDEX idx_levels_program ON academic_levels(program_id);
CREATE INDEX idx_cohorts_program ON cohorts(program_id);
CREATE INDEX idx_cohorts_level ON cohorts(level_id);
CREATE INDEX idx_faculty_user ON faculty(user_id);
CREATE INDEX idx_faculty_dept ON faculty(department_id);
CREATE INDEX idx_modules_dept ON modules(department_id);
