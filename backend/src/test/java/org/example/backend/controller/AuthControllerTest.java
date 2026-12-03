package org.example.backend.controller;

import org.example.backend.dto.RegisterRequest;
import org.example.backend.dto.UserResponse;
import org.example.backend.exception.ConflictException;
import org.example.backend.model.Role;
import org.example.backend.security.SecurityConfig;
import org.example.backend.service.AuthService;
import org.example.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private final UserResponse anna =
            new UserResponse("1", "Anna", "Schmidt", "anna@move.de", Role.STUDENT);

    @Test
    void register_returnsCreated() throws Exception {
        when(authService.register(any())).thenReturn(anna);

        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Anna","lastName":"Schmidt",
                                 "email":"Anna@Move.de","password":"geheim123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("anna@move.de"))
                .andExpect(jsonPath("$.role").value("STUDENT"));

        verify(authService).register(new RegisterRequest("Anna", "Schmidt", "anna@move.de", "geheim123"));
    }

    @Test
    void register_returnsBadRequest_whenEmailInvalid() throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Anna","lastName":"Schmidt",
                                 "email":"keine-mail","password":"geheim123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Bitte gib eine gültige E-Mail-Adresse ein"));

        verifyNoInteractions(authService);
    }

    @Test
    void register_returnsConflict_whenEmailTaken() throws Exception {
        when(authService.register(any())).thenThrow(new ConflictException("Diese E-Mail-Adresse ist bereits registriert"));

        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Anna","lastName":"Schmidt",
                                 "email":"anna@move.de","password":"geheim123"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void login_returnsUser_whenCredentialsValid() throws Exception {
        mockUserInDatabase();
        when(userService.getUserByEmail("anna@move.de")).thenReturn(anna);

        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"anna@move.de","password":"geheim123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Anna"));
    }

    @Test
    void login_returnsUnauthorized_whenPasswordWrong() throws Exception {
        mockUserInDatabase();

        mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"anna@move.de","password":"falsch123"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("E-Mail oder Passwort ist falsch"));
    }

    @Test
    void me_returnsUnauthorized_whenNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "anna@move.de")
    void me_returnsCurrentUser_whenLoggedIn() throws Exception {
        when(userService.getUserByEmail("anna@move.de")).thenReturn(anna);

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("anna@move.de"));
    }

    @Test
    @WithMockUser(username = "anna@move.de")
    void logout_returnsOk() throws Exception {
        mockMvc.perform(post("/api/auth/logout").with(csrf()))
                .andExpect(status().isOk());
    }

    private void mockUserInDatabase() {
        when(userDetailsService.loadUserByUsername("anna@move.de")).thenReturn(
                User.withUsername("anna@move.de")
                        .password(passwordEncoder.encode("geheim123"))
                        .roles("STUDENT")
                        .build());
    }
}