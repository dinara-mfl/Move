package org.example.backend.service;

import org.example.backend.dto.RegisterRequest;
import org.example.backend.dto.UserResponse;
import org.example.backend.exception.ConflictException;
import org.example.backend.model.Role;
import org.example.backend.model.User;
import org.example.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final AuthService authService = new AuthService(userRepository, passwordEncoder);

    private final RegisterRequest request =
            new RegisterRequest(" Anna ", "Schmidt", " Anna@Move.DE ", "geheim123");

    @Test
    void register_savesStudentWithHashedPassword() {
        when(userRepository.existsByEmail("anna@move.de")).thenReturn(false);
        when(passwordEncoder.encode("geheim123")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            return new User("1", u.firstName(), u.lastName(), u.email(), u.passwordHash(), u.role(), u.createdAt());
        });

        UserResponse result = authService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertThat(saved.firstName()).isEqualTo("Anna");
        assertThat(saved.email()).isEqualTo("anna@move.de");
        assertThat(saved.passwordHash()).isEqualTo("HASH");
        assertThat(saved.role()).isEqualTo(Role.STUDENT);
        assertThat(saved.createdAt()).isNotNull();
        assertThat(result).isEqualTo(new UserResponse("1", "Anna", "Schmidt", "anna@move.de", Role.STUDENT));
    }

    @Test
    void register_throwsConflict_whenEmailExists() {
        when(userRepository.existsByEmail("anna@move.de")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(ConflictException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_savesTeacher_whenRoleTeacher() {
        when(userRepository.existsByEmail("anna@move.de")).thenReturn(false);
        when(passwordEncoder.encode("geheim123")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse result = authService.createUser(request, Role.TEACHER);

        assertThat(result.role()).isEqualTo(Role.TEACHER);
    }
}