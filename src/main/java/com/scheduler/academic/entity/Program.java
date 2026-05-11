package com.scheduler.academic.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "programs")
public class Program {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "department_id", nullable = false)
  private Department department;

  @Column(nullable = false, length = 120)
  private String name;

  @Column(nullable = false, unique = true, length = 10)
  private String code;

  @Column(nullable = false)
  private boolean active = true;

  protected Program() {}

  public Program(Department department, String name, String code) {
    this.department = department;
    this.name = name;
    this.code = code;
  }

  public Integer getId() { return id; }
  public Department getDepartment() { return department; }
  public void setDepartment(Department d) { this.department = d; }
  public String getName() { return name; }
  public void setName(String n) { this.name = n; }
  public String getCode() { return code; }
  public void setCode(String c) { this.code = c; }
  public boolean isActive() { return active; }
  public void setActive(boolean a) { this.active = a; }

  @Override public boolean equals(Object o) {
    return o instanceof Program p && Objects.equals(id, p.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}
