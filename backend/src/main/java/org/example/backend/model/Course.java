package org.example.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.DayOfWeek;
import java.time.Instant;

@Document("courses")
public record Course(
        @Id String id,
        String title,
        String style,
        DanceLevel level,
        String description,
        String teacherId,
        DayOfWeek weekday,
        String startTime,
        int durationMinutes,
        String room,
        int capacity,
        Instant createdAt
) {
}