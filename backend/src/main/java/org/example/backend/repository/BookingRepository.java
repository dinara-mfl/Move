package org.example.backend.repository;

import org.example.backend.model.Booking;
import org.example.backend.model.BookingStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends MongoRepository<Booking, String> {

    long countByCourseIdAndDateAndStatus(String courseId, LocalDate date, BookingStatus status);

    boolean existsByCourseIdAndDateAndStudentIdAndStatus(String courseId, LocalDate date,
                                                         String studentId, BookingStatus status);

    List<Booking> findAllByCourseIdAndStatusAndDateGreaterThanEqual(String courseId, BookingStatus status,
                                                                    LocalDate from);

    List<Booking> findAllByStudentId(String studentId);
}