package com.scheduler.academic.dto;

public record ModuleResponse(
    Integer id,
    Integer departmentId,
    String departmentName,
    String code,
    String title,
    short creditHours,
    boolean active
) {}
