package com.scheduler.user.dto;

import com.scheduler.common.web.StrongPassword;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(@NotBlank @StrongPassword String newPassword) {}
