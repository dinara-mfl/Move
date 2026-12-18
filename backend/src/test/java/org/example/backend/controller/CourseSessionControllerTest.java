package org.example.backend.controller;

import org.example.backend.dto.CourseSessionResponse;
import org.example.backend.security.SecurityConfig;
import org.example.backend.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourseSessionController.class)
@Import(SecurityConfig.class)
class CourseSessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService bookingService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void getUpcomingSessions_isPublic() throws Exception {
        when(bookingService.getUpcomingSessions("c1")).thenReturn(List.of(
                new CourseSessionResponse(LocalDate.of(2026, 12, 21), 12, 3, 9)));

        mockMvc.perform(get("/api/courses/c1/sessions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].date").value("2026-12-21"))
                .andExpect(jsonPath("$[0].freeSeats").value(9));
    }
}