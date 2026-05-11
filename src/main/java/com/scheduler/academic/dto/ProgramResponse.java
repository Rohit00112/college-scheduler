package com.scheduler.academic.dto;

public record ProgramResponse(
    Integer id,
    Integer departmentId,
    String departmentName,
    String name,
    String code,
    boolean active
) {}
