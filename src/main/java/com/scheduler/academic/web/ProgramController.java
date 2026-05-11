package com.scheduler.academic.web;

import com.scheduler.academic.dto.*;
import com.scheduler.academic.service.AcademicLevelService;
import com.scheduler.academic.service.ProgramService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/programs")
public class ProgramController {
  private final ProgramService service;
  private final AcademicLevelService levelService;

  public ProgramController(ProgramService service, AcademicLevelService levelService) {
    this.service = service;
    this.levelService = levelService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasRole('SUPER_ADMIN')")
  public ProgramResponse create(@RequestBody @Valid CreateProgramRequest req) {
    return service.create(req);
  }

  @GetMapping
  public List<ProgramResponse> getAll() {
    return service.findAll();
  }

  @PostMapping("/{id}/levels")
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasRole('SUPER_ADMIN')")
  public LevelResponse addLevel(@PathVariable Integer id, @RequestBody @Valid CreateLevelRequest req) {
    if (!id.equals(req.programId())) {
      throw new IllegalArgumentException("Program ID mismatch");
    }
    return levelService.create(req);
  }
}
