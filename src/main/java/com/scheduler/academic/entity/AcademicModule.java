package com.scheduler.academic.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "modules")
public class AcademicModule {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "department_id", nullable = false)
  private Department department;

  @Column(nullable = false, unique = true, length = 20)
  private String code;

  @Column(nullable = false, length = 120)
  private String title;

  @Column(name = "credit_hours", nullable = false)
  private short creditHours;

  @Column(nullable = false)
  private boolean active = true;

  protected AcademicModule() {}

  public AcademicModule(Department department, String code, String title, short creditHours) {
    this.department = department;
    this.code = code;
    this.title = title;
    this.creditHours = creditHours;
  }

  public Integer getId() { return id; }
  public Department getDepartment() { return department; }
  public void setDepartment(Department d) { this.department = d; }
  public String getCode() { return code; }
  public void setCode(String c) { this.code = c; }
  public String getTitle() { return title; }
  public void setTitle(String t) { this.title = t; }
  public short getCreditHours() { return creditHours; }
  public void setCreditHours(short c) { this.creditHours = c; }
  public boolean isActive() { return active; }
  public void setActive(boolean a) { this.active = a; }

  @Override public boolean equals(Object o) {
    return o instanceof AcademicModule m && Objects.equals(id, m.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}
