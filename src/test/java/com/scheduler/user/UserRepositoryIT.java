package com.scheduler.user;

import static org.assertj.core.api.Assertions.assertThat;

import com.scheduler.support.IntegrationTestBase;
import com.scheduler.user.repo.RoleRepository;
import com.scheduler.user.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class UserRepositoryIT extends IntegrationTestBase {
  @Autowired UserRepository users;
  @Autowired RoleRepository roles;

  @Test
  void seedAdminLoadsWithRole() {
    var admin = users.findByEmail("admin@test").orElseThrow();
    assertThat(admin.getFullName()).isEqualTo("Super Admin");
    assertThat(admin.isActive()).isTrue();
    assertThat(admin.getRoles()).extracting("code").contains("SUPER_ADMIN");
  }

  @Test
  void allFiveRolesPresent() {
    assertThat(roles.findAll())
        .extracting("code")
        .containsExactlyInAnyOrder("SUPER_ADMIN", "SCHEDULER", "FACULTY", "HOD", "STUDENT");
  }
}
