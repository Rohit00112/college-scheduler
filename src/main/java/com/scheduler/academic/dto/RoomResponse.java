package com.scheduler.academic.dto;

public record RoomResponse(
    Integer id,
    String roomCode,
    String roomName,
    String roomType,
    int capacity,
    String building,
    boolean active
) {}
