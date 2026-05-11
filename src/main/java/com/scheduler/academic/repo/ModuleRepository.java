package com.scheduler.academic.repo;

import com.scheduler.academic.entity.AcademicModule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface ModuleRepository extends JpaRepository<AcademicModule, Integer> {
  Optional<AcademicModule> findByCode(String code);
  List<AcademicModule> findByDepartmentId(Integer departmentId);
}
