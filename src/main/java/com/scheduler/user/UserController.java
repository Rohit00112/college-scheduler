package com.scheduler.user;

import com.scheduler.common.web.PageResponse;
import com.scheduler.user.dto.*;
import com.scheduler.user.mapper.UserMapper;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class UserController {
  private final UserService svc;
  private final UserMapper mapper;

  public UserController(UserService svc, UserMapper mapper) {
    this.svc = svc;
    this.mapper = mapper;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public UserResponse create(@Valid @RequestBody CreateUserRequest req) {
    return mapper.toResponse(svc.create(req));
  }

  @GetMapping
  public PageResponse<UserResponse> list(
      @RequestParam(required = false) String q,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    var pg = svc.search(q, PageRequest.of(page, Math.min(size, 100)));
    return PageResponse.from(pg.map(mapper::toResponse));
  }

  @GetMapping("/{id}")
  public UserResponse get(@PathVariable Long id) {
    return mapper.toResponse(svc.get(id));
  }

  @PatchMapping("/{id}")
  public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest req) {
    return mapper.toResponse(svc.update(id, req));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    svc.softDelete(id);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{id}/roles")
  public UserResponse assignRoles(
      @PathVariable Long id, @Valid @RequestBody AssignRolesRequest req) {
    return mapper.toResponse(svc.assignRoles(id, req.roles()));
  }

  @PostMapping("/{id}/password")
  public ResponseEntity<Void> resetPassword(
      @PathVariable Long id, @Valid @RequestBody ResetPasswordRequest req) {
    svc.resetPassword(id, req.newPassword());
    return ResponseEntity.noContent().build();
  }
}
