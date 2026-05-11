package com.scheduler.academic.repo;

import com.scheduler.academic.entity.Program;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface ProgramRepository extends JpaRepository<Program, Integer> {
  Optional<Program> findByCode(String code);
  List<Program> findByDepartmentId(Integer departmentId);
}
