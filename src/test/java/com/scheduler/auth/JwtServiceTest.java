package com.scheduler.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.scheduler.common.security.JwtService;
import io.jsonwebtoken.JwtException;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
  static final String SECRET =
      "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
  static final String OTHER =
      "ffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff";

  JwtService svc(String secret, Duration ttl) {
    return new JwtService(secret, ttl, "scheduler");
  }

  @Test
  void signAndVerifyRoundTrip() {
    var s = svc(SECRET, Duration.ofMinutes(15));
    var token = s.issue(42L, List.of("SUPER_ADMIN"));
    var claims = s.parse(token);
    assertThat(claims.getSubject()).isEqualTo("42");
    assertThat(claims.get("roles", List.class)).containsExactly("SUPER_ADMIN");
  }

  @Test
  void expiredTokenRejected() {
    var s = svc(SECRET, Duration.ofMillis(-1));
    var token = s.issue(1L, List.of());
    assertThatThrownBy(() -> s.parse(token)).isInstanceOf(JwtException.class);
  }

  @Test
  void wrongSecretRejected() {
    var token = svc(SECRET, Duration.ofMinutes(15)).issue(1L, List.of());
    var other = svc(OTHER, Duration.ofMinutes(15));
    assertThatThrownBy(() -> other.parse(token)).isInstanceOf(JwtException.class);
  }

  @Test
  void tamperedSignatureRejected() {
    var s = svc(SECRET, Duration.ofMinutes(15));
    var token = s.issue(1L, List.of());
    var tampered = token.substring(0, token.length() - 4) + "AAAA";
    assertThatThrownBy(() -> s.parse(tampered)).isInstanceOf(JwtException.class);
  }
}
