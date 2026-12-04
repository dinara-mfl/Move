package org.example.backend.controller;

import org.example.backend.dto.UserResponse;
import org.example.backend.model.Role;
import org.example.backend.security.SecurityConfig;
import org.example.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminUserController.class)
@Import(SecurityConfig.class)
class AdminUserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void getUsersByRole_returnsUnauthorized_whenNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/admin/users").param("role", "TEACHER"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void getUsersByRole_returnsForbidden_forStudent() throws Exception {
        mockMvc.perform(get("/api/admin/users").param("role", "TEACHER"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void getUsersByRole_returnsForbidden_forTeacher() throws Exception {
        mockMvc.perform(get("/api/admin/users").param("role", "TEACHER"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUsersByRole_returnsUsers_forAdmin() throws Exception {
        when(userService.getUsersByRole(Role.TEACHER)).thenReturn(List.of(
                new UserResponse("1", "Lena", "Wolf", "lena@move.de", Role.TEACHER)));

        mockMvc.perform(get("/api/admin/users").param("role", "TEACHER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("lena@move.de"))
                .andExpect(jsonPath("$[0].role").value("TEACHER"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUsersByRole_returnsBadRequest_whenRoleUnknown() throws Exception {
        mockMvc.perform(get("/api/admin/users").param("role", "TAENZER"))
                .andExpect(status().isBadRequest());
    }
}