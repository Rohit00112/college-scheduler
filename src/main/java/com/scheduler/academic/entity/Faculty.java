package com.scheduler.academic.entity;

import com.scheduler.user.entity.User;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "faculty")
public class Faculty {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false, unique = true)
  private User user;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "department_id", nullable = false)
  private Department department;

  @Column(name = "max_hours", nullable = false)
  private short maxHours = 20;

  @Column(nullable = false)
  private boolean active = true;

  protected Faculty() {}

  public Faculty(User user, Department department) {
    this.user = user;
    this.department = department;
  }

  public Integer getId() { return id; }
  public User getUser() { return user; }
  public void setUser(User u) { this.user = u; }
  public Department getDepartment() { return department; }
  public void setDepartment(Department d) { this.department = d; }
  public short getMaxHours() { return maxHours; }
  public void setMaxHours(short m) { this.maxHours = m; }
  public boolean isActive() { return active; }
  public void setActive(boolean a) { this.active = a; }

  @Override public boolean equals(Object o) {
    return o instanceof Faculty f && Objects.equals(id, f.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}
