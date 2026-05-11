package com.scheduler.academic.service;

import com.scheduler.academic.dto.CreateModuleRequest;
import com.scheduler.academic.dto.ModuleResponse;
import com.scheduler.academic.entity.AcademicModule;
import com.scheduler.academic.mapper.AcademicMapper;
import com.scheduler.academic.repo.ModuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ModuleService {
  private final ModuleRepository repo;
  private final DepartmentService departmentService;
  private final AcademicMapper mapper;

  public ModuleService(ModuleRepository repo, DepartmentService departmentService, AcademicMapper mapper) {
    this.repo = repo;
    this.departmentService = departmentService;
    this.mapper = mapper;
  }

  public ModuleResponse create(CreateModuleRequest req) {
    if (repo.findByCode(req.code()).isPresent()) {
      throw new IllegalArgumentException("Module code already exists: " + req.code());
    }
    var dept = departmentService.getEntity(req.departmentId());
    var m = new AcademicModule(dept, req.code(), req.title(), req.creditHours());
    return mapper.toResponse(repo.save(m));
  }

  @Transactional(readOnly = true)
  public List<ModuleResponse> findAll() {
    return repo.findAll().stream().map(mapper::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public AcademicModule getEntity(Integer id) {
    return repo.findById(id)
        .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Module not found with id: " + id));
  }
}
