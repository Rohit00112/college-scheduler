package com.scheduler.academic.dto;

public record FacultyResponse(
    Integer id,
    Long userId,
    String fullName,
    String email,
    Integer departmentId,
    String departmentName,
    short maxHours,
    boolean active
) {}
