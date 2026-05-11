package com.scheduler.user.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record UserResponse(
    Long id,
    String email,
    String fullName,
    boolean active,
    List<String> roles,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
