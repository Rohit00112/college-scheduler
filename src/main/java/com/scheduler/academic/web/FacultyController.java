package com.scheduler.academic.web;

import com.scheduler.academic.dto.CreateFacultyRequest;
import com.scheduler.academic.dto.FacultyResponse;
import com.scheduler.academic.service.FacultyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/faculty")
public class FacultyController {
  private final FacultyService service;

  public FacultyController(FacultyService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasRole('SUPER_ADMIN')")
  public FacultyResponse create(@RequestBody @Valid CreateFacultyRequest req) {
    return service.create(req);
  }

  @GetMapping
  public List<FacultyResponse> getAll() {
    return service.findAll();
  }
}
