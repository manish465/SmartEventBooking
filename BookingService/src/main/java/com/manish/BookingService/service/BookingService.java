package com.manish.BookingService.service;

import com.manish.BookingService.entitie.Booking;
import com.manish.BookingService.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository repo;
    private final SeatInventory inventory;
    private final RestTemplate restTemplate = new RestTemplate();

    private final String eventServiceBase = "http://localhost:8002";

    @Transactional
    public Booking confirm(String username, Long eventId, int seats) {
        // Quick sanity check: event exists
        ResponseEntity<Void> eventCheck = restTemplate.getForEntity(
                eventServiceBase + "/api/events/" + eventId, Void.class
        );
        if(!eventCheck.getStatusCode().is2xxSuccessful()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        }

        boolean ok = inventory.tryReserve(eventId, seats);
        if(!ok) throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough seats");

        Booking booking = Booking.builder()
                .eventId(eventId)
                .username(username)
                .seats(seats)
                .status(Booking.Status.CONFIRMED)
                .build();

        return repo.save(booking);
    }

    @Transactional
    public void cancel(Long bookingId) {
        Booking booking = repo
                .findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if(booking.getStatus() == Booking.Status.CANCELLED) return;
        booking.setStatus(Booking.Status.CANCELLED);

        inventory.release(booking.getEventId(), booking.getSeats());
    }
}
