package com.scheduler.common.web;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {
  @Override
  public boolean isValid(String value, ConstraintValidatorContext ctx) {
    if (value == null) return true; // pair with @NotNull where required
    if (value.length() < 10) return false;
    boolean hasLetter = false, hasDigit = false;
    for (var c : value.toCharArray()) {
      if (Character.isLetter(c)) hasLetter = true;
      else if (Character.isDigit(c)) hasDigit = true;
      if (hasLetter && hasDigit) return true;
    }
    return false;
  }
}
