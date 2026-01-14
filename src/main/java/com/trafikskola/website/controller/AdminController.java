package com.trafikskola.website.controller;

import com.trafikskola.website.dto.BookingDTO;
import com.trafikskola.website.model.Booking;
import com.trafikskola.website.model.User;
import com.trafikskola.website.service.BookingService;
import com.trafikskola.website.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/bookings")
public class AdminController {

    private final BookingService bookingService;
    private final UserService userService;

    public AdminController(BookingService bookingService, UserService userService) {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    // Admin: view all bookings
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<BookingDTO> allBookings() {
        return bookingService.getAllBookings()
                .stream()
                .map(BookingDTO::new) // convert to DTO
                .collect(Collectors.toList());
    }

    // Admin: cancel any booking
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void adminCancel(@PathVariable Long id,
                            @AuthenticationPrincipal UserDetails userDetails) {
        User admin = userService.findByEmail(userDetails.getUsername());
        bookingService.cancelBooking(id, admin);
    }

    // Admin: update booking status
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public BookingDTO updateStatus(@PathVariable Long id,
                                   @RequestParam Booking.Status status) {
        Booking updated = bookingService.updateBookingStatus(id, status);
        return new BookingDTO(updated);
    }
}
