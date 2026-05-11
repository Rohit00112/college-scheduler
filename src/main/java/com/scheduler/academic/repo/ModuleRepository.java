package com.scheduler.academic.repo;

import com.scheduler.academic.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface ModuleRepository extends JpaRepository<Module, Integer> {
  Optional<Module> findByCode(String code);
  List<Module> findByDepartmentId(Integer departmentId);
}
