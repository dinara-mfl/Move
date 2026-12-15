package org.example.backend.dto;

import org.example.backend.model.Course;
import org.example.backend.model.DanceLevel;

import java.time.DayOfWeek;

public record CourseResponse(
        String id,
        String title,
        String style,
        DanceLevel level,
        String description,
        String teacherId,
        String teacherName,
        DayOfWeek weekday,
        String startTime,
        int durationMinutes,
        String room,
        int capacity
) {
    public static CourseResponse from(Course course, String teacherName) {
        return new CourseResponse(
                course.id(),
                course.title(),
                course.style(),
                course.level(),
                course.description(),
                course.teacherId(),
                teacherName,
                course.weekday(),
                course.startTime(),
                course.durationMinutes(),
                course.room(),
                course.capacity()
        );
    }
}