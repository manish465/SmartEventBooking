package com.manish.BookingService.repository;

import com.manish.BookingService.entitie.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    long countByEventIdAndStatus(Long eventId, Booking.Status status);
}
