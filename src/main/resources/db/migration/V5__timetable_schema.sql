-- V5__timetable_schema.sql

CREATE TABLE timetable_entries (
    id BIGSERIAL PRIMARY KEY,
    module_id INTEGER NOT NULL REFERENCES modules(id),
    faculty_id INTEGER NOT NULL REFERENCES faculty(id),
    room_id INTEGER NOT NULL REFERENCES rooms(id),
    cohort_id INTEGER NOT NULL REFERENCES cohorts(id),
    timeslot_id INTEGER NOT NULL REFERENCES timeslots(id),
    is_published BOOLEAN NOT NULL DEFAULT FALSE,
    version INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Indexes for performance and conflict detection
CREATE INDEX idx_timetable_timeslot ON timetable_entries(timeslot_id);
CREATE INDEX idx_timetable_room ON timetable_entries(room_id, timeslot_id);
CREATE INDEX idx_timetable_faculty ON timetable_entries(faculty_id, timeslot_id);
CREATE INDEX idx_timetable_cohort ON timetable_entries(cohort_id, timeslot_id);
