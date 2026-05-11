package com.scheduler.auth.repo;

import com.scheduler.auth.entity.RefreshToken;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
  Optional<RefreshToken> findByTokenHashAndRevokedAtIsNull(String tokenHash);

  Optional<RefreshToken> findByTokenHash(String tokenHash);

  @Modifying
  @Transactional
  @Query(
      "UPDATE RefreshToken r SET r.revokedAt = :now WHERE r.userId = :userId AND r.revokedAt IS"
          + " NULL")
  int revokeAllForUser(Long userId, OffsetDateTime now);
}
