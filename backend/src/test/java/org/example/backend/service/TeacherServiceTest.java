package org.example.backend.service;

import org.example.backend.exception.ConflictException;
import org.example.backend.exception.NotFoundException;
import org.example.backend.model.Role;
import org.example.backend.model.User;
import org.example.backend.repository.CourseRepository;
import org.example.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TeacherServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final CourseRepository courseRepository = mock(CourseRepository.class);
    private final TeacherService teacherService = new TeacherService(userRepository, courseRepository);

    private final User lena = new User("t1", "Lena", "Wolf", "lena@move.de", "hash", Role.TEACHER, Instant.now());
    private final User anna = new User("s1", "Anna", "Schmidt", "anna@move.de", "hash", Role.STUDENT, Instant.now());

    @Test
    void deleteTeacher_deletes_whenTeacherHasNoCourses() {
        when(userRepository.findById("t1")).thenReturn(Optional.of(lena));
        when(courseRepository.existsByTeacherId("t1")).thenReturn(false);

        teacherService.deleteTeacher("t1");

        verify(userRepository).deleteById("t1");
    }

    @Test
    void deleteTeacher_throwsConflict_whenTeacherHasCourses() {
        when(userRepository.findById("t1")).thenReturn(Optional.of(lena));
        when(courseRepository.existsByTeacherId("t1")).thenReturn(true);

        assertThatThrownBy(() -> teacherService.deleteTeacher("t1")).isInstanceOf(ConflictException.class);
        verify(userRepository, never()).deleteById(any());
    }

    @Test
    void deleteTeacher_throwsNotFound_whenUserIsNoTeacher() {
        when(userRepository.findById("s1")).thenReturn(Optional.of(anna));

        assertThatThrownBy(() -> teacherService.deleteTeacher("s1")).isInstanceOf(NotFoundException.class);
        verify(userRepository, never()).deleteById(any());
    }

    @Test
    void deleteTeacher_throwsNotFound_whenMissing() {
        when(userRepository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teacherService.deleteTeacher("x")).isInstanceOf(NotFoundException.class);
    }
}