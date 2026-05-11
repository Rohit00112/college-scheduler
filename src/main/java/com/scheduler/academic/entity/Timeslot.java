package com.scheduler.academic.entity;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.Objects;

@Entity
@Table(name = "timeslots")
public class Timeslot {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(name = "display_code", nullable = false, unique = true)
  private String displayCode;

  @Column(name = "day_of_week", nullable = false)
  private short dayOfWeek; // 1 (Mon) to 7 (Sun)

  @Column(name = "start_time", nullable = false)
  private LocalTime startTime;

  @Column(name = "end_time", nullable = false)
  private LocalTime endTime;

  protected Timeslot() {}

  public Timeslot(String displayCode, short dayOfWeek, LocalTime startTime, LocalTime endTime) {
    this.displayCode = displayCode;
    this.dayOfWeek = dayOfWeek;
    this.startTime = startTime;
    this.endTime = endTime;
  }

  public Integer getId() { return id; }
  public String getDisplayCode() { return displayCode; }
  public void setDisplayCode(String c) { this.displayCode = c; }
  public short getDayOfWeek() { return dayOfWeek; }
  public void setDayOfWeek(short d) { this.dayOfWeek = d; }
  public LocalTime getStartTime() { return startTime; }
  public void setStartTime(LocalTime s) { this.startTime = s; }
  public LocalTime getEndTime() { return endTime; }
  public void setEndTime(LocalTime e) { this.endTime = e; }

  @Override public boolean equals(Object o) {
    return o instanceof Timeslot ts && Objects.equals(id, ts.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}
