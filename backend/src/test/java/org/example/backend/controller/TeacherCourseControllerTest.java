package org.example.backend.controller;

import org.example.backend.dto.CourseResponse;
import org.example.backend.model.DanceLevel;
import org.example.backend.security.SecurityConfig;
import org.example.backend.service.CourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.DayOfWeek;
import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TeacherCourseController.class)
@Import(SecurityConfig.class)
class TeacherCourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(username = "lena@move.de", roles = "TEACHER")
    void getMyCourses_returnsCoursesOfLoggedInTeacher() throws Exception {
        when(courseService.getCoursesForTeacher("lena@move.de")).thenReturn(List.of(
                new CourseResponse("c1", "Salsa Basics", "Salsa", DanceLevel.BEGINNER, "", "t1",
                        "Lena Wolf", DayOfWeek.MONDAY, "18:00", 60, "Saal 1", 12)));

        mockMvc.perform(get("/api/teacher/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Salsa Basics"));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void getMyCourses_returnsForbidden_forStudent() throws Exception {
        mockMvc.perform(get("/api/teacher/courses"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(courseService);
    }

    @Test
    void getMyCourses_returnsUnauthorized_whenNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/teacher/courses"))
                .andExpect(status().isUnauthorized());
    }
}