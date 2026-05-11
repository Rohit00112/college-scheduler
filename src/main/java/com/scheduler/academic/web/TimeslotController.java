package com.scheduler.academic.web;

import com.scheduler.academic.dto.CreateTimeslotRequest;
import com.scheduler.academic.dto.TimeslotResponse;
import com.scheduler.academic.service.TimeslotService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/timeslots")
public class TimeslotController {
  private final TimeslotService service;

  public TimeslotController(TimeslotService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasRole('SUPER_ADMIN')")
  public TimeslotResponse create(@RequestBody @Valid CreateTimeslotRequest req) {
    return service.create(req);
  }

  @GetMapping
  public List<TimeslotResponse> getAll() {
    return service.findAll();
  }
}
