package com.scheduler.academic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateRoomRequest(
    @NotBlank @Size(max = 20) String roomCode,
    @Size(max = 60) String roomName,
    @NotBlank @Size(max = 20) String roomType,
    int capacity,
    @Size(max = 60) String building
) {}
