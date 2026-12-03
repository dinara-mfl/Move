package org.example.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public record RegisterRequest(
        @NotBlank(message = "Vorname darf nicht leer sein")
        @Size(max = 50, message = "Vorname darf höchstens 50 Zeichen lang sein")
        String firstName,

        @NotBlank(message = "Nachname darf nicht leer sein")
        @Size(max = 50, message = "Nachname darf höchstens 50 Zeichen lang sein")
        String lastName,

        @NotBlank(message = "E-Mail darf nicht leer sein")
        @Email(message = "Bitte gib eine gültige E-Mail-Adresse ein")
        String email,

        @NotBlank(message = "Passwort darf nicht leer sein")
        @Size(min = 8, max = 72, message = "Das Passwort muss zwischen 8 und 72 Zeichen lang sein")
        String password
) {
    public RegisterRequest {
        email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}