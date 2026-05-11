package com.scheduler.auth;

import com.scheduler.auth.dto.LoginRequest;
import com.scheduler.auth.dto.TokenResponse;
import com.scheduler.common.security.JwtService;
import com.scheduler.user.entity.User;
import com.scheduler.user.repo.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final UserRepository users;
  private final PasswordEncoder enc;
  private final JwtService jwt;
  private final RefreshTokenService refresh;
  private final Duration accessTtl;

  public AuthService(
      UserRepository users,
      PasswordEncoder enc,
      JwtService jwt,
      RefreshTokenService refresh,
      @Value("${app.jwt.access-ttl}") Duration accessTtl) {
    this.users = users;
    this.enc = enc;
    this.jwt = jwt;
    this.refresh = refresh;
    this.accessTtl = accessTtl;
  }

  public TokenResponse login(LoginRequest req, HttpServletRequest http) {
    var u = users.findByEmail(req.email()).orElse(null);
    if (u == null || !u.isActive() || !enc.matches(req.password(), u.getPasswordHash())) {
      throw new BadCredentialsException("invalid credentials");
    }
    var roles = u.getRoles().stream().map(r -> r.getCode()).toList();
    var access = jwt.issue(u.getId(), roles);
    var rt = refresh.issue(u.getId(), http);
    return new TokenResponse(access, rt.raw(), accessTtl.getSeconds());
  }

  public TokenResponse refresh(String rawRefresh, HttpServletRequest http) {
    var consumed = refresh.consume(rawRefresh);
    var u = loadActiveById(consumed.getUserId());
    return issueFor(u, http);
  }

  public void logout(String rawRefresh) {
    refresh.revoke(rawRefresh);
  }

  public void logoutAll(Long userId) {
    refresh.revokeAll(userId);
  }

  public User loadActiveById(Long id) {
    return users
        .findById(id)
        .filter(u -> u.isActive())
        .orElseThrow(() -> new BadCredentialsException("user inactive"));
  }

  public TokenResponse issueFor(User u, HttpServletRequest http) {
    var roles = u.getRoles().stream().map(r -> r.getCode()).toList();
    var access = jwt.issue(u.getId(), roles);
    var rt = refresh.issue(u.getId(), http);
    return new TokenResponse(access, rt.raw(), accessTtl.getSeconds());
  }
}
