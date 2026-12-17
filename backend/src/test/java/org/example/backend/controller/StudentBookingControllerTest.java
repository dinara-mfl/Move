package org.example.backend.controller;

import org.example.backend.dto.BookingResponse;
import org.example.backend.exception.ConflictException;
import org.example.backend.model.BookingStatus;
import org.example.backend.security.SecurityConfig;
import org.example.backend.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentBookingController.class)
@Import(SecurityConfig.class)
class StudentBookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService bookingService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private final BookingResponse booking = new BookingResponse("b1", "c1", "Salsa Basics", "Salsa",
            LocalDate.of(2026, 12, 21), "18:00", 60, "Saal 1", "Lena Wolf", BookingStatus.BOOKED);

    @Test
    @WithMockUser(username = "anna@move.de", roles = "STUDENT")
    void book_returnsCreated() throws Exception {
        when(bookingService.book(eq("anna@move.de"), any())).thenReturn(booking);

        mockMvc.perform(post("/api/student/bookings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"courseId":"c1","date":"2026-12-21"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.date").value("2026-12-21"))
                .andExpect(jsonPath("$.status").value("BOOKED"));
    }

    @Test
    @WithMockUser(username = "anna@move.de", roles = "STUDENT")
    void book_returnsBadRequest_whenDateMissing() throws Exception {
        mockMvc.perform(post("/api/student/bookings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"courseId":"c1"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Bitte wähle einen Termin"));

        verifyNoInteractions(bookingService);
    }

    @Test
    @WithMockUser(username = "anna@move.de", roles = "STUDENT")
    void book_returnsConflict_whenFull() throws Exception {
        when(bookingService.book(eq("anna@move.de"), any()))
                .thenThrow(new ConflictException("Dieser Termin ist leider ausgebucht"));

        mockMvc.perform(post("/api/student/bookings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"courseId":"c1","date":"2026-12-21"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Dieser Termin ist leider ausgebucht"));
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void book_returnsForbidden_forTeacher() throws Exception {
        mockMvc.perform(post("/api/student/bookings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"courseId":"c1","date":"2026-12-21"}
                                """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(bookingService);
    }

    @Test
    @WithMockUser(username = "anna@move.de", roles = "STUDENT")
    void getMyBookings_returnsList() throws Exception {
        when(bookingService.getMyBookings("anna@move.de")).thenReturn(List.of(booking));

        mockMvc.perform(get("/api/student/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseTitle").value("Salsa Basics"));
    }

    @Test
    @WithMockUser(username = "anna@move.de", roles = "STUDENT")
    void cancel_returnsCancelledBooking() throws Exception {
        BookingResponse cancelled = new BookingResponse("b1", "c1", "Salsa Basics", "Salsa",
                LocalDate.of(2026, 12, 21), "18:00", 60, "Saal 1", "Lena Wolf", BookingStatus.CANCELLED);
        when(bookingService.cancel("anna@move.de", "b1")).thenReturn(cancelled);

        mockMvc.perform(post("/api/student/bookings/b1/cancel").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}