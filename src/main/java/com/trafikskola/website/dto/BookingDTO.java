package com.trafikskola.website.dto;

import com.trafikskola.website.model.Booking;
import com.trafikskola.website.model.TimeSlot;

import java.time.*;

public class BookingDTO {

    private Long id;
    private String status; // dynamic status for UI
    private LocalDate bookingDate;
    private Long slotId;
    private String courseName;
    private String studentEmail;
    private String studentName;
    private LocalTime startTime;
    private LocalTime endTime;
    private String transmissionType;

    public BookingDTO(Booking booking) {
        this.id = booking.getId();
        this.transmissionType = booking.getTransmissionType().name();

        TimeSlot slot = booking.getTimeSlot();

        if (slot != null) {
            this.slotId = slot.getId();
            this.startTime = slot.getStartTime();
            this.endTime = slot.getEndTime();
            this.bookingDate = slot.getDate();

            if (slot.getCourse() != null) {
                this.courseName = slot.getCourse().getName();
            }

        }

        if (booking.getStudent() != null) {
            this.studentEmail = booking.getStudent().getEmail();
            this.studentName = booking.getStudent().getName();
        }

        // Dynamic status calculation
        this.status = booking.getStatus().name(); // original DB status

        if (booking.getStatus() == Booking.Status.BOOKED && slot != null
                && slot.getDate() != null && slot.getEndTime() != null) {
            ZoneId zone = ZoneId.of("Europe/Stockholm");
            ZonedDateTime slotEnd = slot.getDate().atTime(slot.getEndTime()).atZone(zone);
            ZonedDateTime now = ZonedDateTime.now(zone);

            if (slotEnd.isBefore(now)) {
                this.status = Booking.Status.COMPLETED.name();
            }
        }
    }

    // Getters and setters...
    public Long getId() { return id; }
    public String getStatus() { return status; }
    public LocalDate getBookingDate() { return bookingDate; }
    public Long getSlotId() { return slotId; }
    public String getCourseName() { return courseName; }
    public String getTransmissionType() { return transmissionType; }
    public String getStudentEmail() { return studentEmail; }
    public String getStudentName() { return studentName; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
}
