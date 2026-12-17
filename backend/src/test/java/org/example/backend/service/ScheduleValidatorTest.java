package org.example.backend.service;

import org.example.backend.dto.CourseRequest;
import org.example.backend.exception.BadRequestException;
import org.example.backend.exception.ConflictException;
import org.example.backend.model.Course;
import org.example.backend.model.DanceLevel;
import org.example.backend.repository.CourseRepository;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ScheduleValidatorTest {

    private final CourseRepository courseRepository = mock(CourseRepository.class);
    private final ScheduleValidator validator = new ScheduleValidator(courseRepository);

    private final Course existing = new Course("c1", "Salsa Basics", "Salsa", DanceLevel.BEGINNER, "",
            "t1", DayOfWeek.MONDAY, "18:00", 60, "Saal 1", 12, Instant.now());

    private CourseRequest request(String teacherId, String startTime, int duration, String room) {
        return new CourseRequest("Neuer Kurs", "Bachata", DanceLevel.BEGINNER, "", teacherId,
                DayOfWeek.MONDAY, startTime, duration, room, 10);
    }

    @Test
    void validate_throwsConflict_whenTeacherBusy() {
        when(courseRepository.findAllByWeekday(DayOfWeek.MONDAY)).thenReturn(List.of(existing));
        CourseRequest overlapping = request("t1", "18:30", 60, "Saal 2");

        assertThatThrownBy(() -> validator.validate(null, overlapping, "Lena Wolf"))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Lena Wolf")
                .hasMessageContaining("18:00–19:00");
    }

    @Test
    void validate_throwsConflict_whenRoomBusy_ignoringCaseAndSpaces() {
        when(courseRepository.findAllByWeekday(DayOfWeek.MONDAY)).thenReturn(List.of(existing));
        CourseRequest sameRoom = request("t2", "17:30", 60, " saal 1 ");

        assertThatThrownBy(() -> validator.validate(null, sameRoom, "Tom Berg"))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Saal 1");
    }

    @Test
    void validate_allowsCourseDirectlyAfterwards() {
        when(courseRepository.findAllByWeekday(DayOfWeek.MONDAY)).thenReturn(List.of(existing));

        assertThatCode(() -> validator.validate(null, request("t1", "19:00", 60, "Saal 1"), "Lena Wolf"))
                .doesNotThrowAnyException();
    }

    @Test
    void validate_allowsSameTimeWithOtherTeacherAndRoom() {
        when(courseRepository.findAllByWeekday(DayOfWeek.MONDAY)).thenReturn(List.of(existing));

        assertThatCode(() -> validator.validate(null, request("t2", "18:00", 60, "Saal 2"), "Tom Berg"))
                .doesNotThrowAnyException();
    }

    @Test
    void validate_ignoresTheCourseItself_whenUpdating() {
        when(courseRepository.findAllByWeekday(DayOfWeek.MONDAY)).thenReturn(List.of(existing));

        assertThatCode(() -> validator.validate("c1", request("t1", "18:15", 60, "Saal 1"), "Lena Wolf"))
                .doesNotThrowAnyException();
    }

    @Test
    void validate_throwsBadRequest_whenCourseEndsAfterMidnight() {
        CourseRequest lateCourse = request("t1", "23:30", 60, "Saal 1");

        assertThatThrownBy(() -> validator.validate(null, lateCourse, "Lena Wolf"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void timeHelpers_convertBothWays() {
        assertThat(ScheduleValidator.toMinutes("18:30")).isEqualTo(1110);
        assertThat(ScheduleValidator.formatMinutes(1110)).isEqualTo("18:30");
    }
}