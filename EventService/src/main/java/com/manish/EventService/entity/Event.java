package com.manish.EventService.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false)
    private String title;
    private String description;
    @Column(nullable=false)
    private String organizerUsername;
    @Column(nullable=false)
    private Integer totalSeats;
    @Column(nullable=false)
    private Integer availableSeats;
    private String imageUrl;
    @Column(nullable=false)
    private LocalDateTime startAt;
    @Column(nullable=false)
    private LocalDateTime endAt;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
