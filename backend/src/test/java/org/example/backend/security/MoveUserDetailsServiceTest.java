package org.example.backend.security;

import org.example.backend.model.Role;
import org.example.backend.model.User;
import org.example.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MoveUserDetailsServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final MoveUserDetailsService service = new MoveUserDetailsService(userRepository);

    @Test
    void loadUserByUsername_returnsUserWithRole() {
        User anna = new User("1", "Anna", "Schmidt", "anna@move.de", "hash", Role.TEACHER, Instant.now());
        when(userRepository.findByEmail("anna@move.de")).thenReturn(Optional.of(anna));

        UserDetails result = service.loadUserByUsername("  Anna@Move.de ");

        assertThat(result.getUsername()).isEqualTo("anna@move.de");
        assertThat(result.getPassword()).isEqualTo("hash");
        assertThat(result.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_TEACHER");
    }

    @Test
    void loadUserByUsername_throws_whenUserMissing() {
        when(userRepository.findByEmail("niemand@move.de")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("niemand@move.de"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}