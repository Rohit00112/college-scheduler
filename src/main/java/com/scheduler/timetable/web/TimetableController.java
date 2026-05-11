package com.scheduler.timetable.web;

import com.scheduler.timetable.dto.*;
import com.scheduler.timetable.service.TimetableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/timetable")
public class TimetableController {

    private final TimetableService timetableService;

    public TimetableController(TimetableService timetableService) {
        this.timetableService = timetableService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHEDULER')")
    public TimetableEntryResponse create(@RequestBody @Valid TimetableEntryRequest req) {
        return timetableService.create(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHEDULER')")
    public TimetableEntryResponse update(@PathVariable Long id, @RequestBody @Valid TimetableEntryRequest req) {
        return timetableService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHEDULER')")
    public void delete(@PathVariable Long id) {
        timetableService.delete(id);
    }

    @GetMapping("/cohort/{id}")
    public List<TimetableEntryResponse> getByCohort(@PathVariable Integer id) {
        return timetableService.getCohortSchedule(id);
    }

    @GetMapping("/faculty/{id}")
    public List<TimetableEntryResponse> getByFaculty(@PathVariable Integer id) {
        return timetableService.getFacultySchedule(id);
    }

    @GetMapping("/room/{id}")
    public List<TimetableEntryResponse> getByRoom(@PathVariable Integer id) {
        return timetableService.getRoomSchedule(id);
    }
}
