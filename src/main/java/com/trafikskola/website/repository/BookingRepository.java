package com.trafikskola.website.repository;

import com.trafikskola.website.model.Booking;
import com.trafikskola.website.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByStudent(User student);

    List<Booking> findByStatus(Booking.Status status);
}

