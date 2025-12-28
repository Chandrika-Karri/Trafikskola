package com.trafikskola.website.dto;

import com.trafikskola.website.model.Booking;
import com.trafikskola.website.model.TimeSlot;

import java.time.LocalDate;
import java.time.LocalTime;

public class BookingDTO {

    private Long id;
    private String status;
    private LocalDate bookingDate; // will now show the slot date
    private Long slotId;
    private String courseName;
    private String studentEmail;
    private String studentName;
    private LocalTime startTime;
    private LocalTime endTime;

    public BookingDTO(Booking booking) {
        this.id = booking.getId();

        TimeSlot slot = booking.getTimeSlot();

        if (slot != null) {
            this.slotId = slot.getId();
            this.startTime = slot.getStartTime();
            this.endTime = slot.getEndTime();

            if (slot.getCourse() != null) {
                this.courseName = slot.getCourse().getName();
            }

            // Set the bookingDate to the slot's date (so frontend shows correct date)
            this.bookingDate = slot.getDate();
        }

        if (booking.getStudent() != null) {
            this.studentEmail = booking.getStudent().getEmail();
            this.studentName = booking.getStudent().getName();
        }

        // Dynamic status: show COMPLETED if slot already ended
        this.status = booking.getStatus().name();
        if (booking.getStatus() == Booking.Status.BOOKED && slot != null && slot.getDate() != null) {
            LocalDate today = LocalDate.now();
            LocalTime now = LocalTime.now();
            if (slot.getDate().isBefore(today) || (slot.getDate().isEqual(today) && slot.getEndTime().isBefore(now))) {
                this.status = Booking.Status.COMPLETED.name();
            }
        }
    }

    // Getters & setters
    public Long getId() { return id; }
    public String getStatus() { return status; }
    public LocalDate getBookingDate() { return bookingDate; }
    public Long getSlotId() { return slotId; }
    public String getCourseName() { return courseName; }
    public String getStudentEmail() { return studentEmail; }
    public String getStudentName() { return studentName; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }

    public void setId(Long id) { this.id = id; }
    public void setStatus(String status) { this.status = status; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
    public void setSlotId(Long slotId) { this.slotId = slotId; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
}
