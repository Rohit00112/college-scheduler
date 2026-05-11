package com.scheduler.academic.dto;

import java.time.LocalTime;

public record TimeslotResponse(
    Integer id,
    String displayCode,
    short dayOfWeek,
    LocalTime startTime,
    LocalTime endTime
) {}
