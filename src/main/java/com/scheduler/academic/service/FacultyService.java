package com.scheduler.academic.service;

import com.scheduler.academic.dto.CreateFacultyRequest;
import com.scheduler.academic.dto.FacultyResponse;
import com.scheduler.academic.entity.Faculty;
import com.scheduler.academic.mapper.AcademicMapper;
import com.scheduler.academic.repo.FacultyRepository;
import com.scheduler.user.repo.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class FacultyService {
  private final FacultyRepository repo;
  private final UserRepository userRepo;
  private final DepartmentService departmentService;
  private final AcademicMapper mapper;

  public FacultyService(FacultyRepository repo, UserRepository userRepo, 
                       DepartmentService departmentService, AcademicMapper mapper) {
    this.repo = repo;
    this.userRepo = userRepo;
    this.departmentService = departmentService;
    this.mapper = mapper;
  }

  public FacultyResponse create(CreateFacultyRequest req) {
    if (repo.findByUserId(req.userId()).isPresent()) {
      throw new IllegalArgumentException("User is already assigned as faculty");
    }
    var user = userRepo.findById(req.userId())
        .orElseThrow(() -> new EntityNotFoundException("User not found: " + req.userId()));
    var dept = departmentService.getEntity(req.departmentId());
    
    var f = new Faculty(user, dept);
    if (req.maxHours() > 0) f.setMaxHours(req.maxHours());
    
    return mapper.toResponse(repo.save(f));
  }

  @Transactional(readOnly = true)
  public List<FacultyResponse> findAll() {
    return repo.findAll().stream().map(mapper::toResponse).toList();
  }
}
