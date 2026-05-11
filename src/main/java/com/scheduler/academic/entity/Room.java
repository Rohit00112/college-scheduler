package com.scheduler.academic.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "rooms")
public class Room {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(name = "room_code", nullable = false, unique = true, length = 20)
  private String roomCode;

  @Column(name = "room_name", length = 60)
  private String roomName;

  @Column(name = "room_type", nullable = false, length = 20)
  private String roomType;

  @Column(nullable = false)
  private int capacity;

  @Column(length = 60)
  private String building;

  @Column(nullable = false)
  private boolean active = true;

  protected Room() {}

  public Room(String roomCode, String roomType, int capacity) {
    this.roomCode = roomCode;
    this.roomType = roomType;
    this.capacity = capacity;
  }

  public Integer getId() { return id; }
  public String getRoomCode() { return roomCode; }
  public void setRoomCode(String c) { this.roomCode = c; }
  public String getRoomName() { return roomName; }
  public void setRoomName(String n) { this.roomName = n; }
  public String getRoomType() { return roomType; }
  public void setRoomType(String t) { this.roomType = t; }
  public int getCapacity() { return capacity; }
  public void setCapacity(int c) { this.capacity = c; }
  public String getBuilding() { return building; }
  public void setBuilding(String b) { this.building = b; }
  public boolean isActive() { return active; }
  public void setActive(boolean a) { this.active = a; }

  @Override public boolean equals(Object o) {
    return o instanceof Room r && Objects.equals(id, r.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}
