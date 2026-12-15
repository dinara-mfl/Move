package org.example.backend.controller;

import org.example.backend.dto.UserResponse;
import org.example.backend.exception.ConflictException;
import org.example.backend.model.Role;
import org.example.backend.security.SecurityConfig;
import org.example.backend.service.AuthService;
import org.example.backend.service.TeacherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminTeacherController.class)
@Import(SecurityConfig.class)
class AdminTeacherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private TeacherService teacherService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void createTeacher_returnsCreatedTeacher() throws Exception {
        when(authService.createUser(any(), eq(Role.TEACHER)))
                .thenReturn(new UserResponse("t1", "Lena", "Wolf", "lena@move.de", Role.TEACHER));

        mockMvc.perform(post("/api/admin/teachers").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Lena","lastName":"Wolf",
                                 "email":"lena@move.de","password":"geheim123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("TEACHER"));
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void createTeacher_returnsForbidden_forTeacher() throws Exception {
        mockMvc.perform(post("/api/admin/teachers").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteTeacher_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/admin/teachers/t1").with(csrf()))
                .andExpect(status().isNoContent());

        verify(teacherService).deleteTeacher("t1");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteTeacher_returnsConflict_whenTeacherHasCourses() throws Exception {
        doThrow(new ConflictException("Diese Lehrkraft hat noch Kurse."))
                .when(teacherService).deleteTeacher("t1");

        mockMvc.perform(delete("/api/admin/teachers/t1").with(csrf()))
                .andExpect(status().isConflict());
    }
}