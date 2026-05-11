package com.scheduler.academic.service;

import com.scheduler.academic.dto.CreateDepartmentRequest;
import com.scheduler.academic.dto.DepartmentResponse;
import com.scheduler.academic.entity.Department;
import com.scheduler.academic.mapper.AcademicMapper;
import com.scheduler.academic.repo.DepartmentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class DepartmentService {
  private final DepartmentRepository repo;
  private final AcademicMapper mapper;

  public DepartmentService(DepartmentRepository repo, AcademicMapper mapper) {
    this.repo = repo;
    this.mapper = mapper;
  }

  public DepartmentResponse create(CreateDepartmentRequest req) {
    if (repo.findByCode(req.code()).isPresent()) {
      throw new IllegalArgumentException("Department code already exists: " + req.code());
    }
    var d = new Department(req.name(), req.code());
    return mapper.toResponse(repo.save(d));
  }

  @Transactional(readOnly = true)
  public List<DepartmentResponse> findAll() {
    return repo.findAll().stream().map(mapper::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public Department getEntity(Integer id) {
    return repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Department not found: " + id));
  }
}
