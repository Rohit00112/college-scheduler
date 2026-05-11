package com.scheduler.academic.service;

import com.scheduler.academic.dto.CreateCohortRequest;
import com.scheduler.academic.dto.CohortResponse;
import com.scheduler.academic.entity.Cohort;
import com.scheduler.academic.mapper.AcademicMapper;
import com.scheduler.academic.repo.CohortRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class CohortService {
  private final CohortRepository repo;
  private final ProgramService programService;
  private final AcademicLevelService levelService;
  private final AcademicMapper mapper;

  public CohortService(CohortRepository repo, ProgramService programService, 
                      AcademicLevelService levelService, AcademicMapper mapper) {
    this.repo = repo;
    this.programService = programService;
    this.levelService = levelService;
    this.mapper = mapper;
  }

  public CohortResponse create(CreateCohortRequest req) {
    if (repo.findByDisplayCode(req.displayCode()).isPresent()) {
      throw new IllegalArgumentException("Cohort display code already exists: " + req.displayCode());
    }
    var program = programService.getEntity(req.programId());
    var level = levelService.getEntity(req.levelId());
    
    var c = new Cohort(program, level, req.groupCode(), req.displayCode());
    c.setCapacity(req.capacity());
    return mapper.toResponse(repo.save(c));
  }

  @Transactional(readOnly = true)
  public List<CohortResponse> findAll() {
    return repo.findAll().stream().map(mapper::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public Cohort getEntity(Integer id) {
    return repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Cohort not found: " + id));
  }
}
