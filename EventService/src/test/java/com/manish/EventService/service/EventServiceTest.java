package com.manish.EventService.service;

import com.manish.EventService.dto.CreateEventRequest;
import com.manish.EventService.dto.EventResponse;
import com.manish.EventService.entity.Event;
import com.manish.EventService.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EventServiceTest {
    @Mock
    private EventRepository repo;
    @Mock private S3Client s3;
    @InjectMocks
    private EventService service;

    @BeforeEach
    void init() {
        ReflectionTestUtils.setField(service, "bucket", "event-images");
    }

    @Test
    void createEvent_withoutImage_works() {
        CreateEventRequest req = new CreateEventRequest("Title","Desc",100,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2));
        Event saved = Event.builder().id(1L).title("Title").description("Desc")
                .organizerUsername("org").totalSeats(100).availableSeats(100)
                .startAt(req.startAt()).endAt(req.endAt()).build();
        when(repo.save(any())).thenReturn(saved);

        EventResponse res = service.create("org", req, null);

        assertEquals(1L, res.id());
        verify(s3, never()).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }
}
