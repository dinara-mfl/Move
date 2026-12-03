package org.example.backend.service;

import lombok.RequiredArgsConstructor;
import org.example.backend.dto.UserResponse;
import org.example.backend.exception.NotFoundException;
import org.example.backend.model.Role;
import org.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<UserResponse> getUsersByRole(Role role) {
        return userRepository.findAllByRole(role).stream()
                .map(UserResponse::from)
                .toList();
    }

    public UserResponse getUserById(String id) {
        return userRepository.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new NotFoundException("Benutzer mit ID " + id + " nicht gefunden"));
    }

    public UserResponse getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(UserResponse::from)
                .orElseThrow(() -> new NotFoundException("Benutzer mit E-Mail " + email + " nicht gefunden"));
    }
}