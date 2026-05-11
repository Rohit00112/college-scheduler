package com.scheduler.academic.repo;

import com.scheduler.academic.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface FacultyRepository extends JpaRepository<Faculty, Integer> {
  Optional<Faculty> findByUserId(Long userId);
  List<Faculty> findByDepartmentId(Integer departmentId);
}
