package com.scheduler.academic.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "departments")
public class Department {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(nullable = false, unique = true, length = 100)
  private String name;

  @Column(nullable = false, unique = true, length = 10)
  private String code;

  protected Department() {}

  public Department(String name, String code) {
    this.name = name;
    this.code = code;
  }

  public Integer getId() { return id; }
  public String getName() { return name; }
  public void setName(String n) { this.name = n; }
  public String getCode() { return code; }
  public void setCode(String c) { this.code = c; }

  @Override public boolean equals(Object o) {
    return o instanceof Department d && Objects.equals(id, d.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}
