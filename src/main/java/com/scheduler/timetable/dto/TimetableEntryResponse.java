package com.scheduler.timetable.dto;

import java.time.OffsetDateTime;

public record TimetableEntryResponse(
    Long id,
    Integer moduleId,
    String moduleCode,
    String moduleTitle,
    Integer facultyId,
    String facultyName,
    Integer roomId,
    String roomName,
    Integer cohortId,
    String cohortCode,
    Integer timeslotId,
    String timeslotDisplay,
    boolean published,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {}
