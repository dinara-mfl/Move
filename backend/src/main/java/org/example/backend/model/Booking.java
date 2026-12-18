package org.example.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;

@Document("bookings")
public record Booking(
        @Id String id,
        String courseId,
        String studentId,
        LocalDate date,
        BookingStatus status,
        Instant createdAt,
        Instant cancelledAt
) {
    public Booking cancel(Instant when) {
        return new Booking(id, courseId, studentId, date, BookingStatus.CANCELLED, createdAt, when);
    }
}