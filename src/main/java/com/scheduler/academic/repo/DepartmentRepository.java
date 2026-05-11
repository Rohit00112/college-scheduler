package com.scheduler.academic.repo;

import com.scheduler.academic.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Integer> {
  Optional<Department> findByCode(String code);
}
