package com.scheduler.academic.dto;

public record CohortResponse(
    Integer id,
    Integer programId,
    String programCode,
    Integer levelId,
    String levelCode,
    String groupCode,
    String displayCode,
    int capacity,
    boolean active
) {}
