package org.example.backend.dto;

import org.example.backend.model.BookingStatus;

import java.time.LocalDate;

public record BookingResponse(
        String id,
        String courseId,
        String courseTitle,
        String style,
        LocalDate date,
        String startTime,
        int durationMinutes,
        String room,
        String teacherName,
        BookingStatus status
) {
}