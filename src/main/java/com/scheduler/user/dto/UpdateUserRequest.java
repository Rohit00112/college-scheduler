package com.scheduler.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
    @Email String email, @Size(max = 120) String fullName, Boolean active) {}
