package org.example.backend.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Locale;

public record LoginRequest(
        @NotBlank(message = "E-Mail darf nicht leer sein")
        String email,

        @NotBlank(message = "Passwort darf nicht leer sein")
        String password
) {
    public LoginRequest {
        email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}