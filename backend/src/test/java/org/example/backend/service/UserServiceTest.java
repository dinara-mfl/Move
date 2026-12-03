package org.example.backend.service;

import org.example.backend.dto.UserResponse;
import org.example.backend.exception.NotFoundException;
import org.example.backend.model.Role;
import org.example.backend.model.User;
import org.example.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserService userService = new UserService(userRepository);

    private final User anna = new User(
            "1", "Anna", "Schmidt", "anna@move.de", "hash", Role.TEACHER, Instant.now());

    @Test
    void getUsersByRole_returnsUsersWithoutPassword() {
        when(userRepository.findAllByRole(Role.TEACHER)).thenReturn(List.of(anna));

        List<UserResponse> result = userService.getUsersByRole(Role.TEACHER);

        assertThat(result).containsExactly(
                new UserResponse("1", "Anna", "Schmidt", "anna@move.de", Role.TEACHER));
        verify(userRepository).findAllByRole(Role.TEACHER);
    }

    @Test
    void getUserById_returnsUser_whenExists() {
        when(userRepository.findById("1")).thenReturn(Optional.of(anna));

        UserResponse result = userService.getUserById("1");

        assertThat(result.email()).isEqualTo("anna@move.de");
    }

    @Test
    void getUserById_throwsNotFound_whenMissing() {
        when(userRepository.findById("42")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById("42"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("42");
    }

    @Test
    void getUserByEmail_returnsUser_whenExists() {
        when(userRepository.findByEmail("anna@move.de")).thenReturn(Optional.of(anna));

        UserResponse result = userService.getUserByEmail("anna@move.de");

        assertThat(result.id()).isEqualTo("1");
    }

    @Test
    void getUserByEmail_throwsNotFound_whenMissing() {
        when(userRepository.findByEmail("x@move.de")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByEmail("x@move.de"))
                .isInstanceOf(NotFoundException.class);
    }
}