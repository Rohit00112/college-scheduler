package com.scheduler.academic.service;

import com.scheduler.academic.dto.CreateProgramRequest;
import com.scheduler.academic.dto.ProgramResponse;
import com.scheduler.academic.entity.Program;
import com.scheduler.academic.mapper.AcademicMapper;
import com.scheduler.academic.repo.ProgramRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ProgramService {
  private final ProgramRepository repo;
  private final DepartmentService departmentService;
  private final AcademicMapper mapper;

  public ProgramService(ProgramRepository repo, DepartmentService departmentService, AcademicMapper mapper) {
    this.repo = repo;
    this.departmentService = departmentService;
    this.mapper = mapper;
  }

  public ProgramResponse create(CreateProgramRequest req) {
    if (repo.findByCode(req.code()).isPresent()) {
      throw new IllegalArgumentException("Program code already exists: " + req.code());
    }
    var dept = departmentService.getEntity(req.departmentId());
    var p = new Program(dept, req.name(), req.code());
    return mapper.toResponse(repo.save(p));
  }

  @Transactional(readOnly = true)
  public List<ProgramResponse> findAll() {
    return repo.findAll().stream().map(mapper::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public Program getEntity(Integer id) {
    return repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Program not found: " + id));
  }
}
