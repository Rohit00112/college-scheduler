package com.scheduler.academic.web;

import com.scheduler.academic.dto.CreateDepartmentRequest;
import com.scheduler.academic.dto.DepartmentResponse;
import com.scheduler.academic.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
  private final DepartmentService service;

  public DepartmentController(DepartmentService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasRole('SUPER_ADMIN')")
  public DepartmentResponse create(@RequestBody @Valid CreateDepartmentRequest req) {
    return service.create(req);
  }

  @GetMapping
  public List<DepartmentResponse> getAll() {
    return service.findAll();
  }
}
