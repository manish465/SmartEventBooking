package com.manish.BookingService.entitie;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false)
    private Long eventId;
    @Column(nullable=false)
    private String username;
    @Column(nullable=false)
    private Integer seats; // typically 1
    @Enumerated(EnumType.STRING)
    private Status status;

    public enum Status { CONFIRMED, CANCELLED }
}
