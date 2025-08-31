package com.manish.BookingService.controller;

import com.manish.BookingService.dto.CreateBookingRequest;
import com.manish.BookingService.entitie.Booking;
import com.manish.BookingService.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService service;

    @PostMapping
    public Booking create(@RequestBody @Valid CreateBookingRequest req) {
        return service.confirm(req.username(), req.eventId(), req.seats());
    }

    @PostMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id) {
        service.cancel(id);
    }
}
