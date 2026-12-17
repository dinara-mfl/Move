package org.example.backend.repository;

import org.example.backend.model.Course;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.DayOfWeek;
import java.util.List;

public interface CourseRepository extends MongoRepository<Course, String> {

    boolean existsByTeacherId(String teacherId);

    List<Course> findAllByWeekday(DayOfWeek weekday);

    List<Course> findAllByTeacherId(String teacherId);
}