package org.example.backend.service;

import org.example.backend.dto.CourseRequest;
import org.example.backend.dto.CourseResponse;
import org.example.backend.exception.BadRequestException;
import org.example.backend.exception.NotFoundException;
import org.example.backend.model.Course;
import org.example.backend.model.DanceLevel;
import org.example.backend.model.Role;
import org.example.backend.model.User;
import org.example.backend.repository.CourseRepository;
import org.example.backend.repository.UserRepository;
import org.example.backend.exception.ConflictException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.DayOfWeek;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CourseServiceTest {

    private final CourseRepository courseRepository = mock(CourseRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final ScheduleValidator scheduleValidator = new ScheduleValidator(courseRepository);
    private final CourseService courseService = new CourseService(courseRepository, userRepository, scheduleValidator);

    private final User lena = new User("t1", "Lena", "Wolf", "lena@move.de", "hash", Role.TEACHER, Instant.now());
    private final User anna = new User("s1", "Anna", "Schmidt", "anna@move.de", "hash", Role.STUDENT, Instant.now());

    private final Instant created = Instant.parse("2026-12-01T10:00:00Z");

    private final CourseRequest request = new CourseRequest(
            " Salsa Basics ", "Salsa", DanceLevel.BEGINNER, " Für Einsteiger ", "t1",
            DayOfWeek.MONDAY, "18:30", 60, "Saal 1", 12);

    private Course course(String id, DayOfWeek weekday, String startTime) {
        return new Course(id, "Kurs " + id, "Salsa", DanceLevel.BEGINNER, "", "t1",
                weekday, startTime, 60, "Saal 1", 12, created);
    }

    @Test
    void getAllCourses_returnsCoursesSortedByWeekdayAndTime_withTeacherName() {
        when(courseRepository.findAll()).thenReturn(List.of(
                course("c3", DayOfWeek.WEDNESDAY, "10:00"),
                course("c2", DayOfWeek.MONDAY, "19:00"),
                course("c1", DayOfWeek.MONDAY, "17:00")));
        when(userRepository.findAllById(anyIterable())).thenReturn(List.of(lena));

        List<CourseResponse> result = courseService.getAllCourses();

        assertThat(result).extracting(CourseResponse::id).containsExactly("c1", "c2", "c3");
        assertThat(result.getFirst().teacherName()).isEqualTo("Lena Wolf");
    }

    @Test
    void getAllCourses_usesUnknown_whenTeacherMissing() {
        when(courseRepository.findAll()).thenReturn(List.of(course("c1", DayOfWeek.MONDAY, "17:00")));
        when(userRepository.findAllById(anyIterable())).thenReturn(List.of());

        assertThat(courseService.getAllCourses().getFirst().teacherName()).isEqualTo("Unbekannt");
    }

    @Test
    void getCourse_returnsCourse_whenExists() {
        when(courseRepository.findById("c1")).thenReturn(Optional.of(course("c1", DayOfWeek.MONDAY, "17:00")));
        when(userRepository.findById("t1")).thenReturn(Optional.of(lena));

        CourseResponse result = courseService.getCourse("c1");

        assertThat(result.title()).isEqualTo("Kurs c1");
        assertThat(result.teacherName()).isEqualTo("Lena Wolf");
    }

    @Test
    void getCourse_throwsNotFound_whenMissing() {
        when(courseRepository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.getCourse("x")).isInstanceOf(NotFoundException.class);
    }

    @Test
    void createCourse_savesTrimmedCourse_whenTeacherValid() {
        when(userRepository.findById("t1")).thenReturn(Optional.of(lena));
        when(courseRepository.save(any(Course.class))).thenAnswer(invocation -> {
            Course c = invocation.getArgument(0);
            return new Course("new", c.title(), c.style(), c.level(), c.description(), c.teacherId(),
                    c.weekday(), c.startTime(), c.durationMinutes(), c.room(), c.capacity(), c.createdAt());
        });

        CourseResponse result = courseService.createCourse(request);

        ArgumentCaptor<Course> captor = ArgumentCaptor.forClass(Course.class);
        verify(courseRepository).save(captor.capture());
        assertThat(captor.getValue().title()).isEqualTo("Salsa Basics");
        assertThat(captor.getValue().description()).isEqualTo("Für Einsteiger");
        assertThat(captor.getValue().createdAt()).isNotNull();
        assertThat(result.id()).isEqualTo("new");
        assertThat(result.teacherName()).isEqualTo("Lena Wolf");
    }

    @Test
    void createCourse_throwsBadRequest_whenTeacherMissing() {
        when(userRepository.findById("t1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.createCourse(request)).isInstanceOf(BadRequestException.class);
        verify(courseRepository, never()).save(any());
    }

    @Test
    void createCourse_throwsBadRequest_whenUserIsNoTeacher() {
        CourseRequest withStudent = new CourseRequest("Salsa", "Salsa", DanceLevel.BEGINNER, null, "s1",
                DayOfWeek.MONDAY, "18:30", 60, "Saal 1", 12);
        when(userRepository.findById("s1")).thenReturn(Optional.of(anna));

        assertThatThrownBy(() -> courseService.createCourse(withStudent)).isInstanceOf(BadRequestException.class);
    }

    @Test
    void updateCourse_keepsCreatedAt() {
        when(courseRepository.findById("c1")).thenReturn(Optional.of(course("c1", DayOfWeek.MONDAY, "17:00")));
        when(userRepository.findById("t1")).thenReturn(Optional.of(lena));
        when(courseRepository.save(any(Course.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CourseResponse result = courseService.updateCourse("c1", request);

        ArgumentCaptor<Course> captor = ArgumentCaptor.forClass(Course.class);
        verify(courseRepository).save(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo("c1");
        assertThat(captor.getValue().createdAt()).isEqualTo(created);
        assertThat(result.title()).isEqualTo("Salsa Basics");
    }

    @Test
    void updateCourse_throwsNotFound_whenMissing() {
        when(courseRepository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.updateCourse("x", request)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteCourse_deletes_whenExists() {
        when(courseRepository.existsById("c1")).thenReturn(true);

        courseService.deleteCourse("c1");

        verify(courseRepository).deleteById("c1");
    }

    @Test
    void deleteCourse_throwsNotFound_whenMissing() {
        when(courseRepository.existsById("x")).thenReturn(false);

        assertThatThrownBy(() -> courseService.deleteCourse("x")).isInstanceOf(NotFoundException.class);
        verify(courseRepository, never()).deleteById(any());
    }

    @Test
    void createCourse_throwsConflict_whenTeacherAlreadyTeachesAtThatTime() {
        when(userRepository.findById("t1")).thenReturn(Optional.of(lena));
        when(courseRepository.findAllByWeekday(DayOfWeek.MONDAY))
                .thenReturn(List.of(course("c1", DayOfWeek.MONDAY, "18:00")));

        assertThatThrownBy(() -> courseService.createCourse(request)).isInstanceOf(ConflictException.class);
        verify(courseRepository, never()).save(any());
    }

    @Test
    void getCoursesForTeacher_returnsOnlyOwnCoursesSorted() {
        when(userRepository.findByEmail("lena@move.de")).thenReturn(Optional.of(lena));
        when(courseRepository.findAllByTeacherId("t1")).thenReturn(List.of(
                course("c2", DayOfWeek.FRIDAY, "10:00"),
                course("c1", DayOfWeek.MONDAY, "18:00")));

        List<CourseResponse> result = courseService.getCoursesForTeacher("lena@move.de");

        assertThat(result).extracting(CourseResponse::id).containsExactly("c1", "c2");
        assertThat(result).allMatch(c -> c.teacherName().equals("Lena Wolf"));
    }

    @Test
    void getCoursesForTeacher_throwsNotFound_whenUserMissing() {
        when(userRepository.findByEmail("x@move.de")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.getCoursesForTeacher("x@move.de"))
                .isInstanceOf(NotFoundException.class);
    }
}