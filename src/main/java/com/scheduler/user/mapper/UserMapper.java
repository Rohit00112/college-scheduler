package com.scheduler.user.mapper;

import com.scheduler.user.dto.UserResponse;
import com.scheduler.user.entity.Role;
import com.scheduler.user.entity.User;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface UserMapper {
  @Mapping(target = "roles", source = "roles", qualifiedByName = "rolesToCodes")
  UserResponse toResponse(User u);

  @Named("rolesToCodes")
  default List<String> rolesToCodes(Set<Role> roles) {
    return roles == null
        ? List.of()
        : roles.stream().map(Role::getCode).sorted().collect(Collectors.toList());
  }
}
