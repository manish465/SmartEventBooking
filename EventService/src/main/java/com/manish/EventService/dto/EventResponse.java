package com.manish.EventService.dto;

import com.manish.EventService.entity.Event;
import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        String title,
        String description,
        String organizerUsername,
        Integer totalSeats,
        Integer availableSeats,
        String imageUrl,
        LocalDateTime startAt,
        LocalDateTime endAt
) {
    public static EventResponse from(Event e) {
        return new EventResponse(
                e.getId(),
                e.getTitle(),
                e.getDescription(),
                e.getOrganizerUsername(),
                e.getTotalSeats(),
                e.getAvailableSeats(),
                e.getImageUrl(),
                e.getStartAt(),
                e.getEndAt()
        );
    }
}
