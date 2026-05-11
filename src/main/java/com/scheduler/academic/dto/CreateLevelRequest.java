package com.scheduler.academic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateLevelRequest(
    @NotNull Integer programId,
    @NotBlank @Size(max = 10) String levelCode,
    short yearNo
) {}
