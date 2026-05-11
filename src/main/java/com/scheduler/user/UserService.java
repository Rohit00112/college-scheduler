package com.scheduler.user;

import com.scheduler.user.dto.CreateUserRequest;
import com.scheduler.user.dto.UpdateUserRequest;
import com.scheduler.user.entity.User;
import com.scheduler.user.repo.RoleRepository;
import com.scheduler.user.repo.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.HashSet;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
  private final UserRepository users;
  private final RoleRepository roles;
  private final PasswordEncoder enc;

  public UserService(UserRepository users, RoleRepository roles, PasswordEncoder enc) {
    this.users = users;
    this.roles = roles;
    this.enc = enc;
  }

  @Transactional
  public User create(CreateUserRequest req) {
    if (users.existsByEmail(req.email())) {
      throw new DataIntegrityViolationException("email exists");
    }
    var found = roles.findByCodeIn(req.roles());
    if (found.size() != req.roles().size()) {
      throw new IllegalArgumentException("unknown role code");
    }
    var u = new User(req.email(), enc.encode(req.password()), req.fullName());
    u.setRoles(new HashSet<>(found));
    return users.save(u);
  }

  @Transactional(readOnly = true)
  public Page<User> search(String q, Pageable p) {
    return users.search(q, p);
  }

  @Transactional(readOnly = true)
  public User get(Long id) {
    return users.findById(id).orElseThrow(() -> new EntityNotFoundException("user " + id));
  }

  @Transactional
  public User update(Long id, UpdateUserRequest req) {
    var u = get(id);
    if (req.email() != null) u.setEmail(req.email());
    if (req.fullName() != null) u.setFullName(req.fullName());
    if (req.active() != null) u.setActive(req.active());
    return u;
  }

  @Transactional
  public void softDelete(Long id) {
    var u = get(id);
    u.setActive(false);
  }

  @Transactional
  public User assignRoles(Long id, List<String> codes) {
    var u = get(id);
    var found = roles.findByCodeIn(codes);
    if (found.size() != codes.size()) {
      throw new IllegalArgumentException("unknown role code");
    }
    u.setRoles(new HashSet<>(found));
    return u;
  }

  @Transactional
  public void resetPassword(Long id, String newPassword) {
    var u = get(id);
    u.setPasswordHash(enc.encode(newPassword));
  }
}
