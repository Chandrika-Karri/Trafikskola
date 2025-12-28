package com.trafikskola.website.controller;

import com.trafikskola.website.model.Booking;
import com.trafikskola.website.service.BookingService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin
public class AdminController {

    private final BookingService bookingService;

    public AdminController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Admin sees all bookings
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Booking> allBookings() {
        return bookingService.getAllBookings();
    }

    // Admin updates booking status
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Booking updateStatus(@PathVariable Long id, @RequestBody Booking.Status status) {
        return bookingService.updateBookingStatus(id, status);
    }

}
