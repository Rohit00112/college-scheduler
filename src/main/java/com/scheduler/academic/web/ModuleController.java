package com.scheduler.academic.web;

import com.scheduler.academic.dto.CreateModuleRequest;
import com.scheduler.academic.dto.ModuleResponse;
import com.scheduler.academic.service.ModuleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/modules")
public class ModuleController {
  private final ModuleService service;

  public ModuleController(ModuleService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasRole('SUPER_ADMIN')")
  public ModuleResponse create(@RequestBody @Valid CreateModuleRequest req) {
    return service.create(req);
  }

  @GetMapping
  public List<ModuleResponse> getAll() {
    return service.findAll();
  }
}
