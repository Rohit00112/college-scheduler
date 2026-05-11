package com.scheduler.auth;

import com.scheduler.auth.dto.LoginRequest;
import com.scheduler.auth.dto.MeResponse;
import com.scheduler.auth.dto.RefreshRequest;
import com.scheduler.auth.dto.TokenResponse;
import com.scheduler.common.security.CurrentUser;
import com.scheduler.common.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
  private final AuthService auth;

  public AuthController(AuthService auth) {
    this.auth = auth;
  }

  @PostMapping("/login")
  public TokenResponse login(@Valid @RequestBody LoginRequest req, HttpServletRequest http) {
    return auth.login(req, http);
  }

  @PostMapping("/refresh")
  public TokenResponse refresh(@Valid @RequestBody RefreshRequest req, HttpServletRequest http) {
    return auth.refresh(req.refreshToken(), http);
  }

  @PostMapping("/logout")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void logout(@Valid @RequestBody RefreshRequest req) {
    auth.logout(req.refreshToken());
  }

  @PostMapping("/logout-all")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void logoutAll(@CurrentUser UserPrincipal me) {
    auth.logoutAll(me.id());
  }

  @GetMapping("/me")
  public MeResponse me(@CurrentUser UserPrincipal me) {
    var u = auth.loadActiveById(me.id());
    return new MeResponse(
        u.getId(),
        u.getEmail(),
        u.getFullName(),
        u.getRoles().stream().map(r -> r.getCode()).toList());
  }
}
