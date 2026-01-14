package com.trafikskola.website.controller;


import com.trafikskola.website.dto.BookingDTO;
import com.trafikskola.website.model.Booking;
import com.trafikskola.website.model.TimeSlot;
import com.trafikskola.website.model.TransmissionType;
import com.trafikskola.website.model.User;
import com.trafikskola.website.service.BookingService;
import com.trafikskola.website.service.TimeSlotService;
import com.trafikskola.website.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/slots")
@CrossOrigin
public class StudentSlotController {

    private final TimeSlotService service;
    private final UserService userService;
    private final BookingService bookingService;

    public StudentSlotController(TimeSlotService service, UserService userService, BookingService bookingService) {
        this.userService = userService;
        this.service = service;
        this.bookingService = bookingService;
    }

    @GetMapping
    public List<TimeSlot> getSlots(
            @RequestParam Long courseId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return service.getSlots(courseId, date);
    }

    // ✅ STUDENT booking endpoint (YES, REQUIRED)
    @PostMapping("/book/{slotId}")
    @PreAuthorize("hasRole('STUDENT')")
    public BookingDTO bookSlot(
            @PathVariable Long slotId,
            @RequestBody Map<String, String> requestBody,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String transmissionType = requestBody.get("transmissionType");
        User student = userService.findByEmail(userDetails.getUsername());

        Booking booking= bookingService.createBooking(student,slotId, TransmissionType.valueOf(transmissionType));
        return new BookingDTO(booking);
    }
}
