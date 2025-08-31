package com.manish.EventService.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateEventRequest(
        @NotBlank String title,
        String description,
        @NotNull Integer totalSeats,
        @NotNull LocalDateTime startAt,
        @NotNull LocalDateTime endAt
) {}
