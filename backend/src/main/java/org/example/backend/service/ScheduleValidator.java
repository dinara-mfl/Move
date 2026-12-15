package org.example.backend.service;

import lombok.RequiredArgsConstructor;
import org.example.backend.dto.CourseRequest;
import org.example.backend.exception.BadRequestException;
import org.example.backend.exception.ConflictException;
import org.example.backend.model.Course;
import org.example.backend.repository.CourseRepository;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class ScheduleValidator {

    private static final int MINUTES_PER_DAY = 24 * 60;

    private final CourseRepository courseRepository;

    public void validate(String courseId, CourseRequest request, String teacherName) {
        int start = toMinutes(request.startTime());
        int end = start + request.durationMinutes();

        if (end > MINUTES_PER_DAY) {
            throw new BadRequestException("Der Kurs muss vor Mitternacht enden");
        }

        courseRepository.findAllByWeekday(request.weekday()).stream()
                .filter(other -> !other.id().equals(courseId))
                .filter(other -> overlaps(start, end, other))
                .forEach(other -> checkConflict(other, request, teacherName));
    }

    private static void checkConflict(Course other, CourseRequest request, String teacherName) {
        String time = timeRange(other);

        if (other.teacherId().equals(request.teacherId())) {
            throw new ConflictException(teacherName + " unterrichtet zu dieser Zeit bereits „"
                    + other.title() + "“ (" + time + ")");
        }
        if (normalize(other.room()).equals(normalize(request.room()))) {
            throw new ConflictException(other.room() + " ist zu dieser Zeit durch „"
                    + other.title() + "“ belegt (" + time + ")");
        }
    }

    private static boolean overlaps(int start, int end, Course other) {
        int otherStart = toMinutes(other.startTime());
        int otherEnd = otherStart + other.durationMinutes();
        // Zwei Zeiträume überschneiden sich, wenn jeder beginnt, bevor der andere endet
        return start < otherEnd && otherStart < end;
    }

    static int toMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    static String formatMinutes(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }

    private static String timeRange(Course course) {
        int start = toMinutes(course.startTime());
        return formatMinutes(start) + "–" + formatMinutes(start + course.durationMinutes()) + " Uhr";
    }

    private static String normalize(String room) {
        return room.trim().toLowerCase(Locale.ROOT);
    }
}