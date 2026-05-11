package com.scheduler.common.security;

import com.scheduler.user.repo.UserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
  private final JwtService jwt;
  private final UserRepository users;

  public JwtAuthFilter(JwtService jwt, UserRepository users) {
    this.jwt = jwt;
    this.users = users;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    var header = req.getHeader("Authorization");
    if (header != null && header.startsWith("Bearer ")) {
      var token = header.substring(7);
      try {
        var claims = jwt.parse(token);
        var userId = Long.parseLong(claims.getSubject());
        @SuppressWarnings("unchecked")
        var roles = (List<String>) claims.get("roles");

        var user = users.findById(userId).filter(u -> u.isActive()).orElse(null);
        if (user != null) {
          var principal = new UserPrincipal(user.getId(), user.getEmail(), roles);
          var authorities =
              roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList();
          var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
          auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
          SecurityContextHolder.getContext().setAuthentication(auth);
        }
      } catch (JwtException | NumberFormatException ignored) {
        // unauthenticated; let downstream return 401 if endpoint requires auth
      }
    }
    chain.doFilter(req, res);
  }
}
