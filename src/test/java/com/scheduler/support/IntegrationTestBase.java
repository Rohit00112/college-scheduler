package com.scheduler.support;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class IntegrationTestBase {
  @DynamicPropertySource
  static void props(DynamicPropertyRegistry r) {
    var pg = PostgresTestContainer.INSTANCE;
    r.add("spring.datasource.url", pg::getJdbcUrl);
    r.add("spring.datasource.username", pg::getUsername);
    r.add("spring.datasource.password", pg::getPassword);
    r.add("spring.flyway.enabled", () -> "true");
    r.add("spring.flyway.placeholders.admin\\.email", () -> "admin@test");
    r.add(
        "spring.flyway.placeholders.admin\\.password\\.hash",
        () -> new BCryptPasswordEncoder(4).encode("password12"));
    r.add(
        "app.jwt.secret",
        () -> "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
  }
}
