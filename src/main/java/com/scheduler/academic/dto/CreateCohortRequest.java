package com.scheduler.academic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCohortRequest(
    @NotNull Integer programId,
    @NotNull Integer levelId,
    @NotBlank @Size(max = 10) String groupCode,
    @NotBlank @Size(max = 20) String displayCode,
    int capacity
) {}
