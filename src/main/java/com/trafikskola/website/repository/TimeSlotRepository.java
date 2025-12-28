package com.trafikskola.website.repository;

import com.trafikskola.website.model.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    List<TimeSlot> findByCourseIdAndDate(Long courseId, LocalDate date);
    @Query("""
        SELECT s FROM TimeSlot s
        WHERE s.course.id = :courseId
        AND s.date = :date
        AND (
            (:start < s.endTime AND :end > s.startTime)
        )
    """)
    List<TimeSlot> findOverlappingSlots(
            @Param("courseId") Long courseId,
            @Param("date") LocalDate date,
            @Param("start") LocalTime start,
            @Param("end") LocalTime end
    );
}
