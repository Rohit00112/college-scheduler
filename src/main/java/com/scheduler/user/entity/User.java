package com.scheduler.user.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, columnDefinition = "citext")
  private String email;

  @Column(name = "password_hash", nullable = false, length = 72)
  private String passwordHash;

  @Column(name = "full_name", nullable = false, length = 120)
  private String fullName;

  @Column(nullable = false)
  private boolean active = true;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(
      name = "user_roles",
      joinColumns = @JoinColumn(name = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "role_id"))
  private Set<Role> roles = new HashSet<>();

  protected User() {}

  public User(String email, String passwordHash, String fullName) {
    this.email = email;
    this.passwordHash = passwordHash;
    this.fullName = fullName;
  }

  @PrePersist
  void onCreate() {
    var now = OffsetDateTime.now();
    createdAt = now;
    updatedAt = now;
  }

  @PreUpdate
  void onUpdate() {
    updatedAt = OffsetDateTime.now();
  }

  public Long getId() { return id; }
  public String getEmail() { return email; }
  public void setEmail(String e) { this.email = e; }
  public String getPasswordHash() { return passwordHash; }
  public void setPasswordHash(String h) { this.passwordHash = h; }
  public String getFullName() { return fullName; }
  public void setFullName(String n) { this.fullName = n; }
  public boolean isActive() { return active; }
  public void setActive(boolean a) { this.active = a; }
  public OffsetDateTime getCreatedAt() { return createdAt; }
  public OffsetDateTime getUpdatedAt() { return updatedAt; }
  public Set<Role> getRoles() { return roles; }
  public void setRoles(Set<Role> r) { this.roles = r; }

  @Override public boolean equals(Object o) {
    return o instanceof User u && Objects.equals(id, u.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}
