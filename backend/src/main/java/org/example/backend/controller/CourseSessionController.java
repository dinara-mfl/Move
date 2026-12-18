package org.example.backend.controller;

import lombok.RequiredArgsConstructor;
import org.example.backend.dto.CourseSessionResponse;
import org.example.backend.service.BookingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CourseSessionController {

    private final BookingService bookingService;

    @GetMapping("/api/courses/{courseId}/sessions")
    public List<CourseSessionResponse> getUpcomingSessions(@PathVariable String courseId) {
        return bookingService.getUpcomingSessions(courseId);
    }
}