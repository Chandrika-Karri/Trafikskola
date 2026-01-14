package com.trafikskola.website.scheduler;

import com.trafikskola.website.model.Booking;
import com.trafikskola.website.repository.BookingRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.*;
import java.util.List;

@Component
public class BookingStatusUpdater {

    private final BookingRepository bookingRepository;

    public BookingStatusUpdater(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    // Runs every 12 hours
    @Scheduled(fixedRate = 12 * 60 * 60 * 1000)
    public void updateCompletedBookings() {
        ZoneId stockholmZone = ZoneId.of("Europe/Stockholm");
        ZonedDateTime now = ZonedDateTime.now(stockholmZone);

        // Fetch all bookings with BOOKED status
        List<Booking> bookings = bookingRepository.findByStatus(Booking.Status.BOOKED);

        for (Booking booking : bookings) {
            if (booking.getTimeSlot() == null || booking.getTimeSlot().getEndTime() == null || booking.getTimeSlot().getDate() == null) {
                continue;
            }

            LocalDate slotDate = booking.getTimeSlot().getDate();
            LocalTime slotEndTime = booking.getTimeSlot().getEndTime();
            ZonedDateTime slotEnd = ZonedDateTime.of(slotDate, slotEndTime, stockholmZone);

            // Only mark COMPLETED if the slot's end datetime is before now
            if (slotEnd.isBefore(now)) {
                booking.setStatus(Booking.Status.COMPLETED);
                bookingRepository.save(booking); // persist the change
            }
        }
    }
}
