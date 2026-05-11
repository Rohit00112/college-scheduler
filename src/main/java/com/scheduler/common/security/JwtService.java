package com.scheduler.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HexFormat;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtService {
  private final SecretKey key;
  private final Duration accessTtl;
  private final String issuer;

  public JwtService(
      @Value("${app.jwt.secret}") String secret,
      @Value("${app.jwt.access-ttl}") Duration accessTtl,
      @Value("${app.jwt.issuer}") String issuer) {
    var bytes = decodeSecret(secret);
    if (bytes.length < 32) {
      throw new IllegalStateException("app.jwt.secret must be ≥ 32 bytes (256 bits)");
    }
    this.key = Keys.hmacShaKeyFor(bytes);
    this.accessTtl = accessTtl;
    this.issuer = issuer;
  }

  public String issue(Long userId, List<String> roles) {
    var now = Instant.now();
    return Jwts.builder()
        .issuer(issuer)
        .subject(String.valueOf(userId))
        .claim("roles", roles)
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plus(accessTtl)))
        .signWith(key, Jwts.SIG.HS256)
        .compact();
  }

  public Claims parse(String token) {
    return Jwts.parser()
        .verifyWith(key)
        .requireIssuer(issuer)
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  private static byte[] decodeSecret(String s) {
    try {
      return HexFormat.of().parseHex(s);
    } catch (IllegalArgumentException e) {
      return s.getBytes(StandardCharsets.UTF_8);
    }
  }
}
