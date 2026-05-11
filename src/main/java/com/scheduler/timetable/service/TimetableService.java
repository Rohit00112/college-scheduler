package com.scheduler.timetable.service;

import com.scheduler.academic.entity.*;
import com.scheduler.academic.repo.*;
import com.scheduler.timetable.dto.*;
import com.scheduler.timetable.entity.TimetableEntry;
import com.scheduler.timetable.mapper.TimetableMapper;
import com.scheduler.timetable.error.SchedulingConflictException;
import com.scheduler.timetable.repo.TimetableRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TimetableService {

    private final TimetableRepository timetableRepository;
    private final TimetableMapper timetableMapper;
    private final ModuleRepository moduleRepository;
    private final FacultyRepository facultyRepository;
    private final RoomRepository roomRepository;
    private final CohortRepository cohortRepository;
    private final TimeslotRepository timeslotRepository;

    public TimetableService(
            TimetableRepository timetableRepository,
            TimetableMapper timetableMapper,
            ModuleRepository moduleRepository,
            FacultyRepository facultyRepository,
            RoomRepository roomRepository,
            CohortRepository cohortRepository,
            TimeslotRepository timeslotRepository) {
        this.timetableRepository = timetableRepository;
        this.timetableMapper = timetableMapper;
        this.moduleRepository = moduleRepository;
        this.facultyRepository = facultyRepository;
        this.roomRepository = roomRepository;
        this.cohortRepository = cohortRepository;
        this.timeslotRepository = timeslotRepository;
    }

    @Transactional
    public TimetableEntryResponse create(TimetableEntryRequest req) {
        validateConflicts(null, req);

        TimetableEntry entry = new TimetableEntry();
        updateEntryFromRequest(entry, req);

        return timetableMapper.toResponse(timetableRepository.save(entry));
    }

    @Transactional
    public TimetableEntryResponse update(Long id, TimetableEntryRequest req) {
        TimetableEntry entry = timetableRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Timetable entry not found"));

        validateConflicts(id, req);
        updateEntryFromRequest(entry, req);

        return timetableMapper.toResponse(timetableRepository.save(entry));
    }

    @Transactional(readOnly = true)
    public List<TimetableEntryResponse> getCohortSchedule(Integer cohortId) {
        return timetableRepository.findByCohortId(cohortId).stream()
                .map(timetableMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TimetableEntryResponse> getFacultySchedule(Integer facultyId) {
        return timetableRepository.findByFacultyId(facultyId).stream()
                .map(timetableMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TimetableEntryResponse> getRoomSchedule(Integer roomId) {
        return timetableRepository.findByRoomId(roomId).stream()
                .map(timetableMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void delete(Long id) {
        timetableRepository.deleteById(id);
    }

    private void validateConflicts(Long id, TimetableEntryRequest req) {
        if (timetableRepository.existsByRoomAndTimeslot(req.roomId(), req.timeslotId(), id)) {
            throw new SchedulingConflictException("Room is already occupied at this timeslot");
        }
        if (timetableRepository.existsByFacultyAndTimeslot(req.facultyId(), req.timeslotId(), id)) {
            throw new SchedulingConflictException("Faculty is already busy at this timeslot");
        }
        if (timetableRepository.existsByCohortAndTimeslot(req.cohortId(), req.timeslotId(), id)) {
            throw new SchedulingConflictException("Cohort has another class at this timeslot");
        }
    }

    private void updateEntryFromRequest(TimetableEntry entry, TimetableEntryRequest req) {
        entry.setModule(moduleRepository.findById(req.moduleId())
                .orElseThrow(() -> new EntityNotFoundException("Module not found")));
        entry.setFaculty(facultyRepository.findById(req.facultyId())
                .orElseThrow(() -> new EntityNotFoundException("Faculty not found")));
        entry.setRoom(roomRepository.findById(req.roomId())
                .orElseThrow(() -> new EntityNotFoundException("Room not found")));
        entry.setCohort(cohortRepository.findById(req.cohortId())
                .orElseThrow(() -> new EntityNotFoundException("Cohort not found")));
        entry.setTimeslot(timeslotRepository.findById(req.timeslotId())
                .orElseThrow(() -> new EntityNotFoundException("Timeslot not found")));
        entry.setPublished(req.published());
    }
}
