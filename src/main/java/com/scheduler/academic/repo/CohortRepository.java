package com.scheduler.academic.repo;

import com.scheduler.academic.entity.Cohort;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface CohortRepository extends JpaRepository<Cohort, Integer> {
  Optional<Cohort> findByDisplayCode(String displayCode);
  List<Cohort> findByLevelId(Integer levelId);
}
