-- V6__add_timeslot_display_code.sql

ALTER TABLE timeslots ADD COLUMN display_code VARCHAR(50);
-- Fill with default for existing ones (if any)
UPDATE timeslots SET display_code = day_of_week || '-' || start_time || '-' || end_time;
ALTER TABLE timeslots ALTER COLUMN display_code SET NOT NULL;
ALTER TABLE timeslots ADD CONSTRAINT timeslots_display_code_key UNIQUE (display_code);
