package org.example.backend.service;

import org.example.backend.dto.BookingRequest;
import org.example.backend.dto.BookingResponse;
import org.example.backend.dto.CourseSessionResponse;
import org.example.backend.exception.BadRequestException;
import org.example.backend.exception.ConflictException;
import org.example.backend.exception.NotFoundException;
import org.example.backend.model.Booking;
import org.example.backend.model.BookingStatus;
import org.example.backend.model.Course;
import org.example.backend.model.DanceLevel;
import org.example.backend.model.Role;
import org.example.backend.model.User;
import org.example.backend.repository.BookingRepository;
import org.example.backend.repository.CourseRepository;
import org.example.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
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

class BookingServiceTest {

    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");

    private static final Clock NOW = Clock.fixed(Instant.parse("2026-12-16T11:00:00Z"), BERLIN);

    private static final LocalDate NEXT_MONDAY = LocalDate.of(2026, 12, 21);

    private final BookingRepository bookingRepository = mock(BookingRepository.class);
    private final CourseRepository courseRepository = mock(CourseRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);

    private BookingService bookingService;

    private final User anna = new User("s1", "Anna", "Schmidt", "anna@move.de", "hash", Role.STUDENT, Instant.now());
    private final User lena = new User("t1", "Lena", "Wolf", "lena@move.de", "hash", Role.TEACHER, Instant.now());

    private final Course salsa = new Course("c1", "Salsa Basics", "Salsa", DanceLevel.BEGINNER, "", "t1",
            DayOfWeek.MONDAY, "18:00", 60, "Saal 1", 2, Instant.now());

    @BeforeEach
    void setUp() {
        bookingService = new BookingService(bookingRepository, courseRepository, userRepository, NOW);
        when(userRepository.findByEmail("anna@move.de")).thenReturn(Optional.of(anna));
        when(userRepository.findById("t1")).thenReturn(Optional.of(lena));
        when(courseRepository.findById("c1")).thenReturn(Optional.of(salsa));
    }

    private Booking booking(String id, String studentId, LocalDate date, BookingStatus status) {
        return new Booking(id, "c1", studentId, date, status, Instant.now(), null);
    }

    @Test
    void getUpcomingSessions_returnsNextFourWeeksWithFreeSeats() {
        when(bookingRepository.findAllByCourseIdAndStatusAndDateGreaterThanEqual(
                "c1", BookingStatus.BOOKED, LocalDate.of(2026, 12, 16)))
                .thenReturn(List.of(
                        booking("b1", "s1", NEXT_MONDAY, BookingStatus.BOOKED),
                        booking("b2", "s2", NEXT_MONDAY, BookingStatus.BOOKED)));

        List<CourseSessionResponse> result = bookingService.getUpcomingSessions("c1");

        assertThat(result).extracting(CourseSessionResponse::date).containsExactly(
                NEXT_MONDAY, LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 4), LocalDate.of(2027, 1, 11));
        assertThat(result.getFirst().freeSeats()).isZero();
        assertThat(result.get(1).freeSeats()).isEqualTo(2);
    }

    @Test
    void getUpcomingSessions_skipsTodaysLesson_whenItAlreadyStarted() {
        Clock mondayEvening = Clock.fixed(Instant.parse("2026-12-21T17:30:00Z"), BERLIN);
        BookingService service = new BookingService(bookingRepository, courseRepository, userRepository, mondayEvening);

        List<CourseSessionResponse> result = service.getUpcomingSessions("c1");

        assertThat(result.getFirst().date()).isEqualTo(LocalDate.of(2026, 12, 28));
    }

    @Test
    void book_savesBooking_whenAllRulesPass() {
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse result = bookingService.book("anna@move.de", new BookingRequest("c1", NEXT_MONDAY));

        ArgumentCaptor<Booking> captor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(captor.capture());
        assertThat(captor.getValue().studentId()).isEqualTo("s1");
        assertThat(captor.getValue().status()).isEqualTo(BookingStatus.BOOKED);
        assertThat(result.courseTitle()).isEqualTo("Salsa Basics");
        assertThat(result.teacherName()).isEqualTo("Lena Wolf");
    }

    @Test
    void book_throwsBadRequest_whenCourseDoesNotTakePlaceThatDay() {
        BookingRequest tuesday = new BookingRequest("c1", LocalDate.of(2026, 12, 22));

        assertThatThrownBy(() -> bookingService.book("anna@move.de", tuesday))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("findet an diesem Tag nicht statt");
    }

    @Test
    void book_throwsBadRequest_whenDateIsInThePast() {
        BookingRequest lastMonday = new BookingRequest("c1", LocalDate.of(2026, 12, 14));

        assertThatThrownBy(() -> bookingService.book("anna@move.de", lastMonday))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Vergangenheit");
    }

    @Test
    void book_throwsBadRequest_whenDateIsTooFarAhead() {
        BookingRequest inFiveWeeks = new BookingRequest("c1", LocalDate.of(2027, 1, 18));

        assertThatThrownBy(() -> bookingService.book("anna@move.de", inFiveWeeks))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("4 Wochen");
    }

    @Test
    void book_throwsConflict_whenAlreadyBooked() {
        when(bookingRepository.existsByCourseIdAndDateAndStudentIdAndStatus("c1", NEXT_MONDAY, "s1", BookingStatus.BOOKED))
                .thenReturn(true);
        BookingRequest request = new BookingRequest("c1", NEXT_MONDAY);

        assertThatThrownBy(() -> bookingService.book("anna@move.de", request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("bereits gebucht");
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void book_throwsConflict_whenCourseIsFull() {
        when(bookingRepository.countByCourseIdAndDateAndStatus("c1", NEXT_MONDAY, BookingStatus.BOOKED)).thenReturn(2L);
        BookingRequest request = new BookingRequest("c1", NEXT_MONDAY);

        assertThatThrownBy(() -> bookingService.book("anna@move.de", request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("ausgebucht");
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void book_throwsNotFound_whenCourseMissing() {
        when(courseRepository.findById("x")).thenReturn(Optional.empty());
        BookingRequest request = new BookingRequest("x", NEXT_MONDAY);

        assertThatThrownBy(() -> bookingService.book("anna@move.de", request))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getMyBookings_returnsBookingsSortedByDate_andHandlesDeletedCourse() {
        Booking later = booking("b1", "s1", LocalDate.of(2026, 12, 28), BookingStatus.BOOKED);
        Booking earlier = booking("b2", "s1", NEXT_MONDAY, BookingStatus.BOOKED);
        Booking deleted = new Booking("b3", "gone", "s1", LocalDate.of(2026, 12, 7), BookingStatus.BOOKED, Instant.now(), null);
        when(bookingRepository.findAllByStudentId("s1")).thenReturn(List.of(later, earlier, deleted));
        when(courseRepository.findAllById(anyIterable())).thenReturn(List.of(salsa));

        List<BookingResponse> result = bookingService.getMyBookings("anna@move.de");

        assertThat(result).extracting(BookingResponse::id).containsExactly("b3", "b2", "b1");
        assertThat(result.getFirst().courseTitle()).isEqualTo("Gelöschter Kurs");
    }

    @Test
    void cancel_setsStatusCancelled() {
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking("b1", "s1", NEXT_MONDAY, BookingStatus.BOOKED)));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse result = bookingService.cancel("anna@move.de", "b1");

        ArgumentCaptor<Booking> captor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).save(captor.capture());
        assertThat(captor.getValue().status()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(captor.getValue().cancelledAt()).isEqualTo(Instant.now(NOW));
        assertThat(result.status()).isEqualTo(BookingStatus.CANCELLED);
    }

    @Test
    void cancel_throwsNotFound_whenBookingBelongsToSomeoneElse() {
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking("b1", "other", NEXT_MONDAY, BookingStatus.BOOKED)));

        assertThatThrownBy(() -> bookingService.cancel("anna@move.de", "b1"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void cancel_throwsConflict_whenAlreadyCancelled() {
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking("b1", "s1", NEXT_MONDAY, BookingStatus.CANCELLED)));

        assertThatThrownBy(() -> bookingService.cancel("anna@move.de", "b1"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void cancel_throwsBadRequest_whenLessonIsInThePast() {
        when(bookingRepository.findById("b1")).thenReturn(
                Optional.of(booking("b1", "s1", LocalDate.of(2026, 12, 14), BookingStatus.BOOKED)));

        assertThatThrownBy(() -> bookingService.cancel("anna@move.de", "b1"))
                .isInstanceOf(BadRequestException.class);
        verify(bookingRepository, never()).save(any());
    }
}