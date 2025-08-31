package com.manish.BookingService.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateBookingRequest (
    @NotNull
    Long eventId,
    @NotNull
    Integer seats,
    @NotBlank
    String username
){}
