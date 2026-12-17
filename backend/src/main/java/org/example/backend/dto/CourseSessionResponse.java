package org.example.backend.dto;

import java.time.LocalDate;

public record CourseSessionResponse(
        LocalDate date,
        int capacity,
        int bookedCount,
        int freeSeats
) {
}