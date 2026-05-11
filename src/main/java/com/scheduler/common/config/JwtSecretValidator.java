package com.scheduler.common.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("prod")
public class JwtSecretValidator {
  @Value("${app.jwt.secret:}")
  private String secret;

  @PostConstruct
  void validate() {
    if (secret == null || secret.isBlank() || secret.length() < 64) {
      throw new IllegalStateException(
          "APP_JWT_SECRET missing or too short for prod (need ≥32 bytes / 64 hex chars)");
    }
  }
}
