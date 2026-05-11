package com.scheduler.academic.repo;

import com.scheduler.academic.entity.Timeslot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalTime;
import java.util.Optional;

public interface TimeslotRepository extends JpaRepository<Timeslot, Integer> {
  Optional<Timeslot> findByDayOfWeekAndStartTimeAndEndTime(short dayOfWeek, LocalTime startTime, LocalTime endTime);
}
