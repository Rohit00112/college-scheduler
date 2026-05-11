package com.scheduler.auth;

import com.scheduler.auth.entity.RefreshToken;
import com.scheduler.auth.repo.RefreshTokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {
  private final RefreshTokenRepository repo;
  private final Duration ttl;
  private static final SecureRandom RNG = new SecureRandom();

  public RefreshTokenService(
      RefreshTokenRepository repo, @Value("${app.jwt.refresh-ttl}") Duration ttl) {
    this.repo = repo;
    this.ttl = ttl;
  }

  @Transactional
  public Issued issue(Long userId, HttpServletRequest req) {
    var raw = generateRaw();
    var rt = new RefreshToken();
    rt.setUserId(userId);
    rt.setTokenHash(sha256(raw));
    rt.setExpiresAt(OffsetDateTime.now().plus(ttl));
    if (req != null) {
      rt.setUserAgent(truncate(req.getHeader("User-Agent"), 255));
      rt.setIp(req.getRemoteAddr());
    }
    repo.save(rt);
    return new Issued(raw, ttl.getSeconds());
  }

  @Transactional
  public RefreshToken consume(String raw) {
    var hash = sha256(raw);
    var rt =
        repo.findByTokenHashAndRevokedAtIsNull(hash)
            .filter(r -> r.getExpiresAt().isAfter(OffsetDateTime.now()))
            .orElseThrow(() -> new BadCredentialsException("invalid refresh"));
    rt.setRevokedAt(OffsetDateTime.now());
    return rt;
  }

  @Transactional
  public void revoke(String raw) {
    repo.findByTokenHash(sha256(raw))
        .filter(r -> r.getRevokedAt() == null)
        .ifPresent(r -> r.setRevokedAt(OffsetDateTime.now()));
  }

  @Transactional
  public void revokeAll(Long userId) {
    repo.revokeAllForUser(userId, OffsetDateTime.now());
  }

  static String generateRaw() {
    var bytes = new byte[32];
    RNG.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  static String sha256(String s) {
    try {
      var md = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(md.digest(s.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  static String truncate(String s, int max) {
    if (s == null) return null;
    return s.length() > max ? s.substring(0, max) : s;
  }

  public record Issued(String raw, long ttlSeconds) {}
}
