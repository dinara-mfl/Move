package org.example.backend.service;

import lombok.RequiredArgsConstructor;
import org.example.backend.dto.CourseRequest;
import org.example.backend.dto.CourseResponse;
import org.example.backend.exception.BadRequestException;
import org.example.backend.exception.NotFoundException;
import org.example.backend.model.Course;
import org.example.backend.model.Role;
import org.example.backend.model.User;
import org.example.backend.repository.CourseRepository;
import org.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {

    private static final String UNKNOWN_TEACHER = "Unbekannt";

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final ScheduleValidator scheduleValidator;

    public List<CourseResponse> getAllCourses() {
        List<Course> courses = courseRepository.findAll();
        Map<String, String> teacherNames = loadTeacherNames(courses);

        return courses.stream()
                .sorted(Comparator.comparing(Course::weekday).thenComparing(Course::startTime))
                .map(course -> CourseResponse.from(course,
                        teacherNames.getOrDefault(course.teacherId(), UNKNOWN_TEACHER)))
                .toList();
    }

    public List<CourseResponse> getCoursesForTeacher(String email) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Benutzer mit E-Mail " + email + " nicht gefunden"));

        return courseRepository.findAllByTeacherId(teacher.id()).stream()
                .sorted(Comparator.comparing(Course::weekday).thenComparing(Course::startTime))
                .map(course -> CourseResponse.from(course, fullName(teacher)))
                .toList();
    }

    public CourseResponse getCourse(String id) {
        Course course = findCourse(id);
        String teacherName = userRepository.findById(course.teacherId())
                .map(CourseService::fullName)
                .orElse(UNKNOWN_TEACHER);
        return CourseResponse.from(course, teacherName);
    }

    public CourseResponse createCourse(CourseRequest request) {
        User teacher = requireTeacher(request.teacherId());
        scheduleValidator.validate(null, request, fullName(teacher));
        Course saved = courseRepository.save(toCourse(null, request, Instant.now()));
        return CourseResponse.from(saved, fullName(teacher));
    }

    public CourseResponse updateCourse(String id, CourseRequest request) {
        Course existing = findCourse(id);
        User teacher = requireTeacher(request.teacherId());
        scheduleValidator.validate(id, request, fullName(teacher));
        Course saved = courseRepository.save(toCourse(id, request, existing.createdAt()));
        return CourseResponse.from(saved, fullName(teacher));
    }

    public void deleteCourse(String id) {
        if (!courseRepository.existsById(id)) {
            throw new NotFoundException("Kurs mit ID " + id + " nicht gefunden");
        }
        courseRepository.deleteById(id);
    }

    private Course findCourse(String id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Kurs mit ID " + id + " nicht gefunden"));
    }

    private User requireTeacher(String teacherId) {
        return userRepository.findById(teacherId)
                .filter(user -> user.role() == Role.TEACHER)
                .orElseThrow(() -> new BadRequestException("Die gewählte Lehrkraft existiert nicht"));
    }

    private Map<String, String> loadTeacherNames(List<Course> courses) {
        Set<String> teacherIds = courses.stream()
                .map(Course::teacherId)
                .collect(Collectors.toSet());

        Map<String, String> names = new HashMap<>();
        userRepository.findAllById(teacherIds)
                .forEach(user -> names.put(user.id(), fullName(user)));
        return names;
    }

    private static Course toCourse(String id, CourseRequest request, Instant createdAt) {
        return new Course(
                id,
                request.title().trim(),
                request.style().trim(),
                request.level(),
                request.description() == null ? "" : request.description().trim(),
                request.teacherId(),
                request.weekday(),
                request.startTime(),
                request.durationMinutes(),
                request.room().trim(),
                request.capacity(),
                createdAt
        );
    }

    private static String fullName(User user) {
        return user.firstName() + " " + user.lastName();
    }
}