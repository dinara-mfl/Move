package org.example.backend.controller;

import org.example.backend.dto.CourseResponse;
import org.example.backend.exception.NotFoundException;
import org.example.backend.model.DanceLevel;
import org.example.backend.security.SecurityConfig;
import org.example.backend.service.CourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.DayOfWeek;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourseController.class)
@Import(SecurityConfig.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private final CourseResponse salsa = new CourseResponse("c1", "Salsa Basics", "Salsa", DanceLevel.BEGINNER,
            "", "t1", "Lena Wolf", DayOfWeek.MONDAY, "18:30", 60, "Saal 1", 12);

    @Test
    void getAllCourses_isPublic() throws Exception {
        when(courseService.getAllCourses()).thenReturn(List.of(salsa));

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Salsa Basics"))
                .andExpect(jsonPath("$[0].weekday").value("MONDAY"))
                .andExpect(jsonPath("$[0].teacherName").value("Lena Wolf"));
    }

    @Test
    void getCourse_returnsCourse() throws Exception {
        when(courseService.getCourse("c1")).thenReturn(salsa);

        mockMvc.perform(get("/api/courses/c1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startTime").value("18:30"));
    }

    @Test
    void getCourse_returnsNotFound_whenMissing() throws Exception {
        when(courseService.getCourse("x")).thenThrow(new NotFoundException("Kurs mit ID x nicht gefunden"));

        mockMvc.perform(get("/api/courses/x"))
                .andExpect(status().isNotFound());
    }
}