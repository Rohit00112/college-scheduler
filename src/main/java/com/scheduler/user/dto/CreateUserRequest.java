package com.scheduler.user.dto;

import com.scheduler.common.web.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateUserRequest(
    @NotBlank @Email String email,
    @NotBlank @StrongPassword String password,
    @NotBlank @Size(max = 120) String fullName,
    @NotEmpty List<String> roles) {}
