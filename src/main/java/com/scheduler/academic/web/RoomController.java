package com.scheduler.academic.web;

import com.scheduler.academic.dto.CreateRoomRequest;
import com.scheduler.academic.dto.RoomResponse;
import com.scheduler.academic.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
  private final RoomService service;

  public RoomController(RoomService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasRole('SUPER_ADMIN')")
  public RoomResponse create(@RequestBody @Valid CreateRoomRequest req) {
    return service.create(req);
  }

  @GetMapping
  public List<RoomResponse> getAll() {
    return service.findAll();
  }
}
