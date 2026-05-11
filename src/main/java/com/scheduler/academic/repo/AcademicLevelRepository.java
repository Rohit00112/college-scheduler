package com.scheduler.academic.repo;

import com.scheduler.academic.entity.AcademicLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AcademicLevelRepository extends JpaRepository<AcademicLevel, Integer> {
  List<AcademicLevel> findByProgramId(Integer programId);
}
