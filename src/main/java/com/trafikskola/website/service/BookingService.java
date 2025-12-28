package com.trafikskola.website.service;

import com.trafikskola.website.model.Booking;
import com.trafikskola.website.model.Course;
import com.trafikskola.website.model.TimeSlot;
import com.trafikskola.website.model.User;
import com.trafikskola.website.repository.BookingRepository;
import com.trafikskola.website.repository.CourseRepository;
import com.trafikskola.website.repository.TimeSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TimeSlotRepository slotRepo;

    public BookingService(BookingRepository bookingRepository, TimeSlotRepository slotRepo) {
        this.bookingRepository = bookingRepository;
        this.slotRepo = slotRepo;
    }

    // 1️⃣ Create booking for student
    public Booking createBooking(User student, Long slotId) {
        TimeSlot timeSlot = slotRepo.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (timeSlot.isBooked()) {
            throw new RuntimeException("Slot already booked");
        }

        timeSlot.setBooked(true);
        timeSlot.setStudent(student);
        slotRepo.save(timeSlot);


        Booking booking = new Booking();
        booking.setStudent(student);
        booking.setTimeSlot(timeSlot);
      //  booking.setCourse(timeSlot.getCourse());
        booking.setStatus(Booking.Status.BOOKED);

        return bookingRepository.save(booking);
    }

    // 2️⃣ Get bookings for a specific student
    public List<Booking> getBookingsByStudent(User student) {
        return bookingRepository.findByStudent(student);
    }


    // 3️⃣ Cancel booking (student can only cancel their own)
    public void cancelBooking(Long bookingId, User student) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        if (!booking.getStudent().getEmail().equals(student.getEmail())) {
            throw new SecurityException("Cannot cancel others' bookings");
        }

        booking.setStatus(Booking.Status.CANCELLED);
        bookingRepository.save(booking);

        TimeSlot timeSlot = booking.getTimeSlot();
        timeSlot.setBooked(false);
        timeSlot.setStudent(null);
        slotRepo.save(timeSlot);

    }

    // 4️⃣ Admin: Get all bookings
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // 5️⃣ Admin: Update booking status
    public Booking updateBookingStatus(Long bookingId, Booking.Status status) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        booking.setStatus(status);
        return bookingRepository.save(booking);
    }
}
