package com.scheduler.support;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class MigrationsIT extends IntegrationTestBase {
  @Autowired DataSource ds;

  @Test
  void schemaHasUsersAndRolesAndRefreshTokens() {
    var jdbc = new JdbcTemplate(ds);
    var tables = jdbc.queryForList(
        "SELECT table_name FROM information_schema.tables WHERE table_schema='public'",
        String.class);
    assertThat(tables).contains("users", "roles", "user_roles", "refresh_tokens");
  }
}
