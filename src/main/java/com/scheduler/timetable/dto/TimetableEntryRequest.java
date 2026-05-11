package com.scheduler.timetable.dto;

import jakarta.validation.constraints.NotNull;

public record TimetableEntryRequest(
    @NotNull Integer moduleId,
    @NotNull Integer facultyId,
    @NotNull Integer roomId,
    @NotNull Integer cohortId,
    @NotNull Integer timeslotId,
    boolean published
) {}
