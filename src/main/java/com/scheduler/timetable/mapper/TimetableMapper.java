package com.scheduler.timetable.mapper;

import com.scheduler.timetable.dto.TimetableEntryResponse;
import com.scheduler.timetable.entity.TimetableEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TimetableMapper {

    @Mapping(target = "moduleId", source = "module.id")
    @Mapping(target = "moduleCode", source = "module.code")
    @Mapping(target = "moduleTitle", source = "module.title")
    @Mapping(target = "facultyId", source = "faculty.id")
    @Mapping(target = "facultyName", source = "faculty.user.fullName")
    @Mapping(target = "roomId", source = "room.id")
    @Mapping(target = "roomName", source = "room.roomName")
    @Mapping(target = "cohortId", source = "cohort.id")
    @Mapping(target = "cohortCode", source = "cohort.displayCode")
    @Mapping(target = "timeslotId", source = "timeslot.id")
    @Mapping(target = "timeslotDisplay", source = "timeslot.displayCode")
    TimetableEntryResponse toResponse(TimetableEntry entry);
}
