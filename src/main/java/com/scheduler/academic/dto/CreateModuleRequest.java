package com.scheduler.academic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateModuleRequest(
    @NotNull Integer departmentId,
    @NotBlank @Size(max = 20) String code,
    @NotBlank @Size(max = 120) String title,
    short creditHours
) {}
