package com.scheduler.academic.dto;

import java.time.LocalTime;

public record TimeslotResponse(
    Integer id,
    short dayOfWeek,
    LocalTime startTime,
    LocalTime endTime
) {}
