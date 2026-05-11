package com.scheduler.user.repo;

import com.scheduler.user.entity.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Short> {
  Optional<Role> findByCode(String code);
  List<Role> findByCodeIn(List<String> codes);
}
