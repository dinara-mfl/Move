package org.example.backend.service;

import lombok.RequiredArgsConstructor;
import org.example.backend.dto.BookingRequest;
import org.example.backend.dto.BookingResponse;
import org.example.backend.dto.CourseSessionResponse;
import org.example.backend.exception.BadRequestException;
import org.example.backend.exception.ConflictException;
import org.example.backend.exception.NotFoundException;
import org.example.backend.model.Booking;
import org.example.backend.model.BookingStatus;
import org.example.backend.model.Course;
import org.example.backend.model.User;
import org.example.backend.repository.BookingRepository;
import org.example.backend.repository.CourseRepository;
import org.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    static final int BOOKING_WINDOW_WEEKS = 4;

    private final BookingRepository bookingRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    public List<CourseSessionResponse> getUpcomingSessions(String courseId) {
        Course course = findCourse(courseId);
        LocalDate today = LocalDate.now(clock);

        Map<LocalDate, Long> bookedPerDate = bookingRepository
                .findAllByCourseIdAndStatusAndDateGreaterThanEqual(courseId, BookingStatus.BOOKED, today)
                .stream()
                .collect(Collectors.groupingBy(Booking::date, Collectors.counting()));

        return upcomingDates(course).stream()
                .map(date -> {
                    int booked = bookedPerDate.getOrDefault(date, 0L).intValue();
                    return new CourseSessionResponse(date, course.capacity(), booked,
                            Math.max(0, course.capacity() - booked));
                })
                .toList();
    }

    public BookingResponse book(String email, BookingRequest request) {
        User student = findUser(email);
        Course course = findCourse(request.courseId());
        LocalDate date = request.date();

        validateDate(course, date);

        if (bookingRepository.existsByCourseIdAndDateAndStudentIdAndStatus(
                course.id(), date, student.id(), BookingStatus.BOOKED)) {
            throw new ConflictException("Du hast diesen Termin bereits gebucht");
        }

        long booked = bookingRepository.countByCourseIdAndDateAndStatus(course.id(), date, BookingStatus.BOOKED);
        if (booked >= course.capacity()) {
            throw new ConflictException("Dieser Termin ist leider ausgebucht");
        }

        Booking saved = bookingRepository.save(new Booking(
                null, course.id(), student.id(), date, BookingStatus.BOOKED, Instant.now(clock), null));
        return toResponse(saved, course);
    }

    public List<BookingResponse> getMyBookings(String email) {
        User student = findUser(email);
        List<Booking> bookings = bookingRepository.findAllByStudentId(student.id());

        Map<String, Course> courses = courseRepository
                .findAllById(bookings.stream().map(Booking::courseId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Course::id, Function.identity()));

        return bookings.stream()
                .map(booking -> toResponse(booking, courses.get(booking.courseId())))
                .sorted(Comparator.comparing(BookingResponse::date).thenComparing(BookingResponse::startTime))
                .toList();
    }

    public BookingResponse cancel(String email, String bookingId) {
        User student = findUser(email);
        Booking booking = bookingRepository.findById(bookingId)
                .filter(b -> b.studentId().equals(student.id()))
                .orElseThrow(() -> new NotFoundException("Buchung nicht gefunden"));

        if (booking.status() == BookingStatus.CANCELLED) {
            throw new ConflictException("Diese Buchung ist bereits storniert");
        }

        Course course = courseRepository.findById(booking.courseId()).orElse(null);
        LocalDateTime lessonStart = course != null
                ? lessonStart(course, booking.date())
                : booking.date().atStartOfDay();
        if (!lessonStart.isAfter(LocalDateTime.now(clock))) {
            throw new BadRequestException("Vergangene Termine können nicht storniert werden");
        }

        Booking cancelled = bookingRepository.save(booking.cancel(Instant.now(clock)));
        return toResponse(cancelled, course);
    }

    private void validateDate(Course course, LocalDate date) {
        if (!date.getDayOfWeek().equals(course.weekday())) {
            throw new BadRequestException("Der Kurs findet an diesem Tag nicht statt");
        }
        if (!lessonStart(course, date).isAfter(LocalDateTime.now(clock))) {
            throw new BadRequestException("Dieser Termin liegt in der Vergangenheit");
        }
        if (date.isAfter(LocalDate.now(clock).plusWeeks(BOOKING_WINDOW_WEEKS))) {
            throw new BadRequestException("Buchungen sind höchstens " + BOOKING_WINDOW_WEEKS
                    + " Wochen im Voraus möglich");
        }
    }

    private List<LocalDate> upcomingDates(Course course) {
        LocalDate today = LocalDate.now(clock);
        LocalDate lastDay = today.plusWeeks(BOOKING_WINDOW_WEEKS);
        LocalDateTime now = LocalDateTime.now(clock);

        List<LocalDate> dates = new ArrayList<>();
        LocalDate date = today.with(TemporalAdjusters.nextOrSame(course.weekday()));
        while (!date.isAfter(lastDay)) {
            if (lessonStart(course, date).isAfter(now)) {
                dates.add(date);
            }
            date = date.plusWeeks(1);
        }
        return dates;
    }

    private static LocalDateTime lessonStart(Course course, LocalDate date) {
        return date.atTime(LocalTime.parse(course.startTime()));
    }

    private BookingResponse toResponse(Booking booking, Course courseOrNull) {
        Optional<Course> course = Optional.ofNullable(courseOrNull);
        String teacherName = course
                .flatMap(c -> userRepository.findById(c.teacherId()))
                .map(t -> t.firstName() + " " + t.lastName())
                .orElse("Unbekannt");

        return new BookingResponse(
                booking.id(),
                booking.courseId(),
                course.map(Course::title).orElse("Gelöschter Kurs"),
                course.map(Course::style).orElse(""),
                booking.date(),
                course.map(Course::startTime).orElse("00:00"),
                course.map(Course::durationMinutes).orElse(0),
                course.map(Course::room).orElse(""),
                teacherName,
                booking.status()
        );
    }

    private Course findCourse(String id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Kurs mit ID " + id + " nicht gefunden"));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Benutzer mit E-Mail " + email + " nicht gefunden"));
    }
}