package com.scheduler.academic.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record CreateTimeslotRequest(
    @NotNull short dayOfWeek,
    @NotNull LocalTime startTime,
    @NotNull LocalTime endTime
) {}
