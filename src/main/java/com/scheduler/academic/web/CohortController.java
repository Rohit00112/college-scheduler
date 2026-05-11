package com.scheduler.academic.web;

import com.scheduler.academic.dto.CohortResponse;
import com.scheduler.academic.dto.CreateCohortRequest;
import com.scheduler.academic.service.CohortService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cohorts")
public class CohortController {
  private final CohortService service;

  public CohortController(CohortService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasRole('SUPER_ADMIN')")
  public CohortResponse create(@RequestBody @Valid CreateCohortRequest req) {
    return service.create(req);
  }

  @GetMapping
  public List<CohortResponse> getAll() {
    return service.findAll();
  }
}
