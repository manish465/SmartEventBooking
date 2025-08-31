package com.manish.BookingService.service;

import com.manish.BookingService.entitie.Booking;
import com.manish.BookingService.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {
    @Mock
    private BookingRepository repo;
    @Mock
    private SeatInventory inventory;
    @InjectMocks
    private BookingService service;

    @BeforeEach
    void init() {
        // Stub event check: avoid actual HTTP call by overriding restTemplate if you want.
        // For brevity, assume event exists and mock tryReserve behavior.
        ReflectionTestUtils.setField(service, "eventServiceBase", "http://ignored");
    }

    @Test
    void confirm_ok() {
        when(inventory.tryReserve(1L, 1)).thenReturn(true);
        when(repo.save(any())).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(10L);
            return b;
        });
        Booking b = service.confirm("manish", 1L, 1);
        assertEquals(10L, b.getId());
        assertEquals(Booking.Status.CONFIRMED, b.getStatus());
    }

    @Test
    void confirm_insufficientSeats() {
        when(inventory.tryReserve(1L, 5)).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> service.confirm("manish", 1L, 5));
    }
}
