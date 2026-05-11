package com.scheduler.academic.service;

import com.scheduler.academic.dto.CreateTimeslotRequest;
import com.scheduler.academic.dto.TimeslotResponse;
import com.scheduler.academic.entity.Timeslot;
import com.scheduler.academic.mapper.AcademicMapper;
import com.scheduler.academic.repo.TimeslotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class TimeslotService {
  private final TimeslotRepository repo;
  private final AcademicMapper mapper;

  public TimeslotService(TimeslotRepository repo, AcademicMapper mapper) {
    this.repo = repo;
    this.mapper = mapper;
  }

  public TimeslotResponse create(CreateTimeslotRequest req) {
    var existing = repo.findByDayOfWeekAndStartTimeAndEndTime(
        req.dayOfWeek(), req.startTime(), req.endTime());
    if (existing.isPresent()) {
      return mapper.toResponse(existing.get());
    }
    String displayCode = "TS-" + req.dayOfWeek() + "-" + req.startTime().toString().replace(":", "");
    var ts = new Timeslot(displayCode, req.dayOfWeek(), req.startTime(), req.endTime());
    return mapper.toResponse(repo.save(ts));
  }

  @Transactional(readOnly = true)
  public List<TimeslotResponse> findAll() {
    return repo.findAll().stream().map(mapper::toResponse).toList();
  }
}
