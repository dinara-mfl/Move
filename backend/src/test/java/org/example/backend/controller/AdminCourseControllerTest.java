package org.example.backend.controller;

import org.example.backend.dto.CourseResponse;
import org.example.backend.exception.BadRequestException;
import org.example.backend.model.DanceLevel;
import org.example.backend.security.SecurityConfig;
import org.example.backend.service.CourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.DayOfWeek;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminCourseController.class)
@Import(SecurityConfig.class)
class AdminCourseControllerTest {

    private static final String VALID_COURSE = """
            {"title":"Salsa Basics","style":"Salsa","level":"BEGINNER","description":"",
             "teacherId":"t1","weekday":"MONDAY","startTime":"18:30",
             "durationMinutes":60,"room":"Saal 1","capacity":12}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private final CourseResponse salsa = new CourseResponse("c1", "Salsa Basics", "Salsa", DanceLevel.BEGINNER,
            "", "t1", "Lena Wolf", DayOfWeek.MONDAY, "18:30", 60, "Saal 1", 12);

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCourse_returnsCreated_forAdmin() throws Exception {
        when(courseService.createCourse(any())).thenReturn(salsa);

        mockMvc.perform(post("/api/admin/courses").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_COURSE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("c1"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCourse_returnsBadRequest_whenStartTimeInvalid() throws Exception {
        mockMvc.perform(post("/api/admin/courses").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_COURSE.replace("18:30", "25:99")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Startzeit muss im Format HH:mm sein"));

        verifyNoInteractions(courseService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCourse_returnsBadRequest_whenTeacherInvalid() throws Exception {
        when(courseService.createCourse(any())).thenThrow(new BadRequestException("Die gewählte Lehrkraft existiert nicht"));

        mockMvc.perform(post("/api/admin/courses").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_COURSE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Die gewählte Lehrkraft existiert nicht"));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void createCourse_returnsForbidden_forStudent() throws Exception {
        mockMvc.perform(post("/api/admin/courses").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_COURSE))
                .andExpect(status().isForbidden());

        verifyNoInteractions(courseService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateCourse_returnsUpdatedCourse() throws Exception {
        when(courseService.updateCourse(eq("c1"), any())).thenReturn(salsa);

        mockMvc.perform(put("/api/admin/courses/c1").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_COURSE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Salsa Basics"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteCourse_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/admin/courses/c1").with(csrf()))
                .andExpect(status().isNoContent());

        verify(courseService).deleteCourse("c1");
    }
}