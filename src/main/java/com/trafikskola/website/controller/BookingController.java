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

import java.util.stream.Stream;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final UserService userService;

    public BookingController(BookingService bookingService, UserService userService) {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    // STUDENT: my bookings
    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public List<BookingDTO> myBookings(@AuthenticationPrincipal UserDetails userDetails) {
        User student = userService.findByEmail(userDetails.getUsername());
        return bookingService.getBookingsByStudent(student)
                .stream()
                .map(BookingDTO::new)
                .collect(Collectors.toList());
    }

    // ADMIN: all bookings
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public List<BookingDTO> allBookings() {
        return bookingService.getAllBookings()
                .stream()
                .map(BookingDTO::new)
                .collect(Collectors.toList());
    }

    // STUDENT: cancel
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public void cancel(@PathVariable Long id,
                       @AuthenticationPrincipal UserDetails userDetails) {

        User student = userService.findByEmail(userDetails.getUsername());
        bookingService.cancelBooking(id, student);
    }

    // ADMIN: update status
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public BookingDTO updateStatus(@PathVariable Long id,
                                @RequestParam Booking.Status status) {

        Booking updated = bookingService.updateBookingStatus(id, status);
        return new BookingDTO(updated);

    }


}
