package com.scheduler.timetable.repo;

import com.scheduler.timetable.entity.TimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface TimetableRepository extends JpaRepository<TimetableEntry, Long> {

    @Query("SELECT COUNT(e) FROM TimetableEntry e WHERE e.timeslot.id = :timeslotId " +
           "AND (e.room.id = :roomId OR e.faculty.id = :facultyId OR e.cohort.id = :cohortId) " +
           "AND (:id IS NULL OR e.id != :id)")
    long countConflicts(Long id, Integer timeslotId, Integer roomId, Integer facultyId, Integer cohortId);

    List<TimetableEntry> findByCohortId(Integer cohortId);
    List<TimetableEntry> findByFacultyId(Integer facultyId);
    List<TimetableEntry> findByRoomId(Integer roomId);

    @Query("SELECT COUNT(e) > 0 FROM TimetableEntry e WHERE e.room.id = :roomId AND e.timeslot.id = :timeslotId AND (:id IS NULL OR e.id != :id)")
    boolean existsByRoomAndTimeslot(Integer roomId, Integer timeslotId, Long id);

    @Query("SELECT COUNT(e) > 0 FROM TimetableEntry e WHERE e.faculty.id = :facultyId AND e.timeslot.id = :timeslotId AND (:id IS NULL OR e.id != :id)")
    boolean existsByFacultyAndTimeslot(Integer facultyId, Integer timeslotId, Long id);

    @Query("SELECT COUNT(e) > 0 FROM TimetableEntry e WHERE e.cohort.id = :cohortId AND e.timeslot.id = :timeslotId AND (:id IS NULL OR e.id != :id)")
    boolean existsByCohortAndTimeslot(Integer cohortId, Integer timeslotId, Long id);
}
