# College Scheduler — Slice 2: Academic Resources Implementation Plan

**Goal:** Implement the academic domain model (Departments, Programs, Levels, Cohorts, Faculty, Rooms, Modules, Timeslots) with JPA mappings, Flyway migrations, and REST controllers.

**Spec:** `docs/superpowers/specs/2026-05-11-academic-resources-design.md`

---

## Task 1: Flyway Migrations for Academic Resources

- [ ] **Step 1: Create `V3__academic_schema.sql`**
  - Define tables for `departments`, `programs`, `academic_levels`, `cohorts`, `faculty`, `rooms`, `modules`, `timeslots`.
  - Add indexes for foreign keys and common search fields.
- [ ] **Step 2: Verify migration locally**
  - Run `./mvnw flyway:migrate` (with local DB) or run tests.

## Task 2: JPA Entities (The "Organization" Layer)

- [ ] **Step 1: Create `Department.java`**
- [ ] **Step 2: Create `Program.java`**
- [ ] **Step 3: Create `AcademicLevel.java`**
- [ ] **Step 4: Create `Cohort.java`**
- [ ] **Step 5: Create Repositories** for all four.

## Task 3: JPA Entities (The "Resource" Layer)

- [ ] **Step 1: Create `Faculty.java`** (One-to-one with `User`)
- [ ] **Step 2: Create `Room.java`**
- [ ] **Step 3: Create Repositories** for both.

## Task 4: JPA Entities (The "Curriculum & Time" Layer)

- [ ] **Step 1: Create `Module.java`**
- [ ] **Step 2: Create `Timeslot.java`**
- [ ] **Step 3: Create Repositories** for both.

## Task 5: DTOs & Mappers (MapStruct)

- [ ] **Step 1: Define DTOs** for all entities (e.g., `DepartmentResponse`, `CreateProgramRequest`, etc.).
- [ ] **Step 2: Create `AcademicMapper.java`** using MapStruct.

## Task 6: Services & Controllers

- [ ] **Step 1: Implement Services** with business logic (validation, hierarchy checks).
- [ ] **Step 2: Implement Controllers** with `@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHEDULER')")`.

## Task 7: Integration Testing

- [ ] **Step 1: Create `AcademicResourcesIT.java`**
  - Verify full hierarchy creation (Dept -> Program -> Level -> Cohort).
  - Verify Faculty-User linking.
  - Verify validation rules (e.g., duplicate timeslots, capacity checks).

## Task 8: Seed Data (Optional for Dev)

- [ ] **Step 1: Create `V4__seed_academic_data.sql`**
  - Optional: Seed some sample rooms and timeslots for easier development.
