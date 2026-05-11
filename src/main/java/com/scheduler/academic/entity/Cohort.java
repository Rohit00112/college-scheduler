package com.scheduler.academic.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "cohorts")
public class Cohort {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "program_id", nullable = false)
  private Program program;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "level_id", nullable = false)
  private AcademicLevel level;

  @Column(name = "group_code", nullable = false, length = 10)
  private String groupCode;

  @Column(name = "display_code", nullable = false, unique = true, length = 20)
  private String displayCode;

  @Column(nullable = false)
  private int capacity = 30;

  @Column(nullable = false)
  private boolean active = true;

  protected Cohort() {}

  public Cohort(Program program, AcademicLevel level, String groupCode, String displayCode) {
    this.program = program;
    this.level = level;
    this.groupCode = groupCode;
    this.displayCode = displayCode;
  }

  public Integer getId() { return id; }
  public Program getProgram() { return program; }
  public void setProgram(Program p) { this.program = p; }
  public AcademicLevel getLevel() { return level; }
  public void setLevel(AcademicLevel l) { this.level = l; }
  public String getGroupCode() { return groupCode; }
  public void setGroupCode(String g) { this.groupCode = g; }
  public String getDisplayCode() { return displayCode; }
  public void setDisplayCode(String d) { this.displayCode = d; }
  public int getCapacity() { return capacity; }
  public void setCapacity(int c) { this.capacity = c; }
  public boolean isActive() { return active; }
  public void setActive(boolean a) { this.active = a; }

  @Override public boolean equals(Object o) {
    return o instanceof Cohort c && Objects.equals(id, c.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}
