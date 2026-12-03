package org.example.backend.dto;

import org.example.backend.model.Role;
import org.example.backend.model.User;

public record UserResponse(
        String id,
        String firstName,
        String lastName,
        String email,
        Role role
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.id(),
                user.firstName(),
                user.lastName(),
                user.email(),
                user.role()
        );
    }
}