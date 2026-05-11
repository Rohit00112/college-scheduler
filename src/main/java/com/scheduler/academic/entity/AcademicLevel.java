package com.scheduler.academic.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "academic_levels")
public class AcademicLevel {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "program_id", nullable = false)
  private Program program;

  @Column(name = "level_code", nullable = false, length = 10)
  private String levelCode;

  @Column(name = "year_no", nullable = false)
  private short yearNo;

  protected AcademicLevel() {}

  public AcademicLevel(Program program, String levelCode, short yearNo) {
    this.program = program;
    this.levelCode = levelCode;
    this.yearNo = yearNo;
  }

  public Integer getId() { return id; }
  public Program getProgram() { return program; }
  public void setProgram(Program p) { this.program = p; }
  public String getLevelCode() { return levelCode; }
  public void setLevelCode(String l) { this.levelCode = l; }
  public short getYearNo() { return yearNo; }
  public void setYearNo(short y) { this.yearNo = y; }

  @Override public boolean equals(Object o) {
    return o instanceof AcademicLevel al && Objects.equals(id, al.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}
