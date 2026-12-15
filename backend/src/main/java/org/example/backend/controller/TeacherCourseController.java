package org.example.backend.controller;

import lombok.RequiredArgsConstructor;
import org.example.backend.dto.CourseResponse;
import org.example.backend.service.CourseService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/teacher/courses")
@RequiredArgsConstructor
public class TeacherCourseController {

    private final CourseService courseService;

    @GetMapping
    public List<CourseResponse> getMyCourses(@AuthenticationPrincipal UserDetails principal) {
        return courseService.getCoursesForTeacher(principal.getUsername());
    }
}