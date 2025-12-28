package com.trafikskola.website.scheduler;

import com.trafikskola.website.model.Booking;
import com.trafikskola.website.repository.BookingRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class BookingStatusUpdater {

    private final BookingRepository bookingRepository;

    public BookingStatusUpdater(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    // Runs every 12 hours (12 * 60 * 60 * 1000 ms)
    @Scheduled(fixedRate = 12 * 60 * 60 * 1000)
    public void updateCompletedBookings() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        List<Booking> bookings = bookingRepository.findByStatus(Booking.Status.BOOKED);

        for (Booking booking : bookings) {
            if (booking.getBookingDate() == null || booking.getTimeSlot() == null) continue;

            if (booking.getBookingDate().isBefore(today) ||
                    (booking.getBookingDate().isEqual(today) &&
                            booking.getTimeSlot().getEndTime().isBefore(now))) {
                booking.setStatus(Booking.Status.COMPLETED);
                bookingRepository.save(booking); // Updates existing row
            }
        }
    }
}

