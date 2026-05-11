package com.scheduler.academic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateProgramRequest(
    @NotNull Integer departmentId,
    @NotBlank @Size(max = 120) String name,
    @NotBlank @Size(max = 10) String code
) {}
