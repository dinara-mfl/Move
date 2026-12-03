package org.example.backend.config;

import org.example.backend.model.Role;
import org.example.backend.model.User;
import org.example.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminInitializerTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final AdminProperties properties =
            new AdminProperties("Admin@Move.de", "Admin123!", "Move", "Admin");
    private final AdminInitializer initializer =
            new AdminInitializer(userRepository, passwordEncoder, properties);

    @Test
    void run_createsAdmin_whenMissing() {
        when(userRepository.existsByEmail("admin@move.de")).thenReturn(false);
        when(passwordEncoder.encode("Admin123!")).thenReturn("HASH");

        initializer.run(new DefaultApplicationArguments());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().email()).isEqualTo("admin@move.de");
        assertThat(captor.getValue().role()).isEqualTo(Role.ADMIN);
        assertThat(captor.getValue().passwordHash()).isEqualTo("HASH");
    }

    @Test
    void run_doesNothing_whenAdminExists() {
        when(userRepository.existsByEmail("admin@move.de")).thenReturn(true);

        initializer.run(new DefaultApplicationArguments());

        verify(userRepository, never()).save(any());
    }
}