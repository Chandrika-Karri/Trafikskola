package com.trafikskola.website.service;

import com.trafikskola.website.model.*;
import com.trafikskola.website.repository.BookingRepository;
import com.trafikskola.website.repository.CourseRepository;
import com.trafikskola.website.repository.TimeSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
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
    public Booking createBooking(User student, Long slotId, TransmissionType transmissionType) {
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
        booking.setCourse(timeSlot.getCourse());
        booking.setStatus(Booking.Status.BOOKED);
        booking.setTransmissionType(transmissionType);

        return bookingRepository.save(booking);
    }

    // 2️⃣ Get bookings for a specific student
    public List<Booking> getBookingsByStudent(User student) {
        return bookingRepository.findByStudent(student);
    }


    public void cancelBooking(Long bookingId, User user) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        System.out.println("Fetched booking ID: " + booking.getId() + ", date: " + booking.getBookingDate());

        // Only STUDENT has ownership restriction
        if (user.getRole() == Role.STUDENT && !booking.getStudent().getId().equals(user.getId())) {
                throw new IllegalStateException("Students can only cancel their own bookings");
            }
        // Compute slot end in Stockholm timezone
        LocalDate date = booking.getTimeSlot().getDate();
        LocalTime endTime = booking.getTimeSlot().getEndTime();
        ZonedDateTime slotEnd = ZonedDateTime.of(date, endTime, ZoneId.of("Europe/Stockholm"));

        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Europe/Stockholm"));

        System.out.println("Booking date: " + date);
        System.out.println("Slot end time: " + endTime);
        System.out.println("Computed slotEnd: " + slotEnd);
        System.out.println("Now in Stockholm: " + now);



        // Prevent cancelling completed bookings
        if (slotEnd.isBefore(now)) {
            throw new IllegalStateException("Cannot cancel completed booking");
        }

        // Cancel booking
        booking.setStatus(Booking.Status.CANCELLED);
        bookingRepository.save(booking);

        // Free the timeslot
        TimeSlot timeSlot = booking.getTimeSlot();
        if (timeSlot != null) {
            timeSlot.setBooked(false);
            timeSlot.setStudent(null);
            slotRepo.save(timeSlot);
        }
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
