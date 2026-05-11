package com.scheduler.support;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class SeedDataIT extends IntegrationTestBase {
  @Autowired DataSource ds;

  @Test
  void rolesSeededAndSuperAdminExists() {
    var jdbc = new JdbcTemplate(ds);
    var roles = jdbc.queryForList("SELECT code FROM roles ORDER BY code", String.class);
    assertThat(roles)
        .containsExactly("FACULTY", "HOD", "SCHEDULER", "STUDENT", "SUPER_ADMIN");

    var adminCount =
        jdbc.queryForObject(
            "SELECT COUNT(*) FROM users u "
                + "JOIN user_roles ur ON ur.user_id = u.id "
                + "JOIN roles r ON r.id = ur.role_id "
                + "WHERE r.code = 'SUPER_ADMIN'",
            Integer.class);
    assertThat(adminCount).isEqualTo(1);
  }
}
