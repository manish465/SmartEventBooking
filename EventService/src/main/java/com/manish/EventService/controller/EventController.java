package com.manish.EventService.controller;

import com.manish.EventService.dto.CreateEventRequest;
import com.manish.EventService.dto.EventResponse;
import com.manish.EventService.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService service;

    // For now, organizerUsername is a param. Later, take it from JWT.
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EventResponse create(
            @RequestParam String organizerUsername,
            @RequestPart("data") @Valid CreateEventRequest req,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        return service.create(organizerUsername, req, image);
    }

    @GetMapping
    public Page<EventResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return service.list(q, page, size);
    }

    @GetMapping("/{id}")
    public EventResponse get(@PathVariable Long id) { return service.get(id); }

    @PutMapping("/{id}")
    public EventResponse update(@PathVariable Long id, @RequestBody @Valid CreateEventRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
