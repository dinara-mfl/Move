package org.example.backend.service;

import lombok.RequiredArgsConstructor;
import org.example.backend.dto.RegisterRequest;
import org.example.backend.dto.UserResponse;
import org.example.backend.exception.ConflictException;
import org.example.backend.model.Role;
import org.example.backend.model.User;
import org.example.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse register(RegisterRequest request) {
        return createUser(request, Role.STUDENT);
    }

    public UserResponse createUser(RegisterRequest request, Role role) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Diese E-Mail-Adresse ist bereits registriert");
        }

        User user = new User(
                null,
                request.firstName().trim(),
                request.lastName().trim(),
                request.email(),
                passwordEncoder.encode(request.password()),
                role,
                Instant.now()
        );

        return UserResponse.from(userRepository.save(user));
    }
}