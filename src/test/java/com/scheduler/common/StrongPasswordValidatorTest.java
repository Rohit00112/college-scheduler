package com.scheduler.common;

import static org.assertj.core.api.Assertions.assertThat;

import com.scheduler.common.web.StrongPassword;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.Test;

class StrongPasswordValidatorTest {
  record Holder(@NotNull @StrongPassword String pw) {}

  Validator v = Validation.buildDefaultValidatorFactory().getValidator();

  @Test
  void rejectsShortPassword() {
    assertThat(v.validate(new Holder("short1"))).hasSize(1);
  }

  @Test
  void rejectsNoDigits() {
    assertThat(v.validate(new Holder("alphabetsonly"))).hasSize(1);
  }

  @Test
  void rejectsNoLetters() {
    assertThat(v.validate(new Holder("1234567890"))).hasSize(1);
  }

  @Test
  void acceptsTenCharsWithLetterAndDigit() {
    assertThat(v.validate(new Holder("password12"))).isEmpty();
  }
}
