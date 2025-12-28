package com.trafikskola.website.service;

import com.trafikskola.website.model.Course;
import com.trafikskola.website.model.TimeSlot;
import com.trafikskola.website.model.User;
import com.trafikskola.website.repository.CourseRepository;
import com.trafikskola.website.repository.TimeSlotRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class TimeSlotService {

    private final TimeSlotRepository repo;
    private final CourseRepository courseRepository;

    public TimeSlotService(TimeSlotRepository repo,  CourseRepository courseRepository) {
        this.repo = repo;
        this.courseRepository = courseRepository;
    }

    public List<TimeSlot> getSlots(Long courseId, LocalDate date) {
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot view past slots");
        }
        return repo.findByCourseIdAndDate(courseId, date);
    }

    public TimeSlot createSlot(TimeSlot slot) {
        List<TimeSlot> overlaps = repo.findOverlappingSlots(
                slot.getCourse().getId(),
                slot.getDate(),
                slot.getStartTime(),
                slot.getEndTime()
        );
        if (!overlaps.isEmpty()) {
            throw new RuntimeException("Time slot overlaps with existing slots");
        }
        if(slot.getDate().isBefore(LocalDate.now()) && slot.getStartTime().isBefore(LocalTime.now())) {
            throw new IllegalArgumentException("Cannot create slot in the past");
        }
        return repo.save(slot);
    }


    public TimeSlot bookSlot(Long slotId, User student) {
        TimeSlot slot = repo.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot not found"));

        if (slot.isBooked()) {
            throw new RuntimeException("Slot already booked");
        }

        slot.setBooked(true);
        slot.setStudent(student);

        return repo.save(slot);
    }



    public TimeSlot getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Slot not found"));
    }
}
