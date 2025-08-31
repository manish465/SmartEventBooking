package com.manish.EventService.service;

import com.manish.EventService.dto.CreateEventRequest;
import com.manish.EventService.dto.EventResponse;
import com.manish.EventService.entity.Event;
import com.manish.EventService.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository repo;
    private final S3Client s3;

    @Value("${aws.s3.bucket}") private String bucket;

    @Transactional
    public EventResponse create(String organizerUsername, CreateEventRequest req, MultipartFile image) {
        String key = null;

        if (image != null && !image.isEmpty()) {
            key = "events/" + UUID.randomUUID() + "-" + image.getOriginalFilename();

            try {
                s3.putObject(PutObjectRequest.builder()
                                .bucket(bucket).key(key)
                                .contentType(image.getContentType()).build(),
                        RequestBody.fromBytes(image.getBytes()));
            } catch (IOException e) {
                throw new RuntimeException("Failed to upload image", e);
            }
        }

        Event e = Event.builder()
                .title(req.title())
                .description(req.description())
                .organizerUsername(organizerUsername)
                .totalSeats(req.totalSeats())
                .availableSeats(req.totalSeats())
                .imageUrl(key == null ? null : ("http://localhost:4566/" + bucket + "/" + key))
                .startAt(req.startAt())
                .endAt(req.endAt())
                .build();

        return EventResponse.from(repo.save(e));
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> list(String q, int page, int size) {
        Page<Event> p = (q == null || q.isBlank())
                ? repo.findAll(PageRequest.of(page, size, Sort.by("startAt").descending()))
                : repo.findByTitleContainingIgnoreCase(q, PageRequest.of(page, size));
        return p.map(EventResponse::from);
    }

    @Transactional(readOnly = true)
    public EventResponse get(Long id) {
        return repo.findById(id).map(EventResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public EventResponse update(Long id, CreateEventRequest req) {
        Event e = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        e.setTitle(req.title());
        e.setDescription(req.description());
        int seatDelta = req.totalSeats() - e.getTotalSeats();
        e.setTotalSeats(req.totalSeats());
        e.setAvailableSeats(e.getAvailableSeats() + seatDelta); // simple rule; guard for negative if needed
        e.setStartAt(req.startAt());
        e.setEndAt(req.endAt());
        return EventResponse.from(e);
    }

    @Transactional
    public void delete(Long id) {
        repo.deleteById(id);
    }
}
