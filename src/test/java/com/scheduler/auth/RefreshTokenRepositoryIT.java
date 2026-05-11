package com.scheduler.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.scheduler.auth.entity.RefreshToken;
import com.scheduler.auth.repo.RefreshTokenRepository;
import com.scheduler.support.IntegrationTestBase;
import com.scheduler.user.repo.UserRepository;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class RefreshTokenRepositoryIT extends IntegrationTestBase {
  @Autowired RefreshTokenRepository repo;
  @Autowired UserRepository users;

  @Test
  void persistAndLookupByHash() {
    var admin = users.findByEmail("admin@test").orElseThrow();
    var rt = new RefreshToken();
    rt.setUserId(admin.getId());
    rt.setTokenHash("a".repeat(64));
    rt.setExpiresAt(OffsetDateTime.now().plusDays(7));
    repo.save(rt);

    var found = repo.findByTokenHashAndRevokedAtIsNull("a".repeat(64));
    assertThat(found).isPresent();
    assertThat(found.get().getUserId()).isEqualTo(admin.getId());
  }
}
