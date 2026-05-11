package com.scheduler.academic.dto;

import jakarta.validation.constraints.NotNull;

public record CreateFacultyRequest(
    @NotNull Long userId,
    @NotNull Integer departmentId,
    short maxHours
) {}
