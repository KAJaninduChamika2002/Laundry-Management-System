package org.example.laudarymanagement.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.example.laudarymanagement.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByAssignedStaffEmailOrderBySlotStartAsc(String assignedStaffEmail);
    List<Schedule> findByOrderId(Long orderId);

    @Query("SELECT s FROM Schedule s WHERE s.assignedStaffEmail = :staff AND ((s.slotStart < :end AND s.slotEnd > :start))")
    List<Schedule> findConflicts(@Param("staff") String staff,
                                 @Param("start") LocalDateTime start,
                                 @Param("end") LocalDateTime end);
}





