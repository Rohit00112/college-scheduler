package com.scheduler.academic.mapper;

import com.scheduler.academic.dto.*;
import com.scheduler.academic.entity.AcademicModule;
import com.scheduler.academic.entity.AcademicLevel;
import com.scheduler.academic.entity.Cohort;
import com.scheduler.academic.entity.Department;
import com.scheduler.academic.entity.Faculty;
import com.scheduler.academic.entity.Program;
import com.scheduler.academic.entity.Room;
import com.scheduler.academic.entity.Timeslot;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AcademicMapper {

  DepartmentResponse toResponse(Department d);

  LevelResponse toResponse(AcademicLevel al);

  @Mapping(target = "departmentId", source = "department.id")
  @Mapping(target = "departmentName", source = "department.name")
  ProgramResponse toResponse(Program p);

  @Mapping(target = "programId", source = "program.id")
  @Mapping(target = "programCode", source = "program.code")
  @Mapping(target = "levelId", source = "level.id")
  @Mapping(target = "levelCode", source = "level.levelCode")
  CohortResponse toResponse(Cohort c);

  @Mapping(target = "userId", source = "user.id")
  @Mapping(target = "fullName", source = "user.fullName")
  @Mapping(target = "email", source = "user.email")
  @Mapping(target = "departmentId", source = "department.id")
  @Mapping(target = "departmentName", source = "department.name")
  FacultyResponse toResponse(Faculty f);

  RoomResponse toResponse(Room r);

  @Mapping(target = "departmentId", source = "department.id")
  @Mapping(target = "departmentName", source = "department.name")
  ModuleResponse toResponse(AcademicModule m);

  TimeslotResponse toResponse(Timeslot t);
}
