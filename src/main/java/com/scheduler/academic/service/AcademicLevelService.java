package com.scheduler.academic.service;

import com.scheduler.academic.dto.CreateLevelRequest;
import com.scheduler.academic.dto.LevelResponse;
import com.scheduler.academic.entity.AcademicLevel;
import com.scheduler.academic.mapper.AcademicMapper;
import com.scheduler.academic.repo.AcademicLevelRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AcademicLevelService {
  private final AcademicLevelRepository repo;
  private final ProgramService programService;
  private final AcademicMapper mapper;

  public AcademicLevelService(AcademicLevelRepository repo, ProgramService programService, AcademicMapper mapper) {
    this.repo = repo;
    this.programService = programService;
    this.mapper = mapper;
  }

  public LevelResponse create(CreateLevelRequest req) {
    var program = programService.getEntity(req.programId());
    var level = new AcademicLevel(program, req.levelCode(), req.yearNo());
    return mapper.toResponse(repo.save(level));
  }

  @Transactional(readOnly = true)
  public AcademicLevel getEntity(Integer id) {
    return repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Academic Level not found: " + id));
  }
}
