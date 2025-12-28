package com.trafikskola.website.service;

import com.trafikskola.website.model.Course;
import com.trafikskola.website.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository repo;

    public CourseService(CourseRepository repo) {
        this.repo = repo;
    }

    public List<Course> getAllCourses() {
        return repo.findAll();
    }

    public Course save(Course course) {
        return repo.save(course);
    }

    public Course updateCourse(Long id, Course updatedCourse) {
        // Fetch existing course
        Course existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        // Update fields
        existing.setName(updatedCourse.getName());
        existing.setPrice(updatedCourse.getPrice());
        existing.setDuration(updatedCourse.getDuration());

        // Save and return
        return repo.save(existing);
    }


    public void delete(Long id) {
        repo.deleteById(id);
    }
}

