package com.trafikskola.website.controller;

import com.trafikskola.website.model.TimeSlot;
import com.trafikskola.website.model.User;
import com.trafikskola.website.service.TimeSlotService;
import com.trafikskola.website.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

@RestController
@RequestMapping("/api/admin/slots")
@CrossOrigin
public class TimeSlotController {

    private final TimeSlotService service;


    public TimeSlotController(TimeSlotService service) {
        this.service = service;
    }

    // ADMIN create slot (already exists)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public TimeSlot createSlot(@RequestBody TimeSlot slot) {

        return service.createSlot(slot);
    }





}
