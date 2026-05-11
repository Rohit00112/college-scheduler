package com.scheduler.user.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "roles")
public class Role {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Short id;

  @Column(nullable = false, unique = true, length = 32)
  private String code;

  protected Role() {}

  public Short getId() { return id; }
  public String getCode() { return code; }

  @Override public boolean equals(Object o) {
    return o instanceof Role r && Objects.equals(id, r.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}
