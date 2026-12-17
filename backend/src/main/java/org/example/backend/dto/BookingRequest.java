package org.example.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BookingRequest(
        @NotBlank(message = "Bitte wähle einen Kurs")
        String courseId,

        @NotNull(message = "Bitte wähle einen Termin")
        LocalDate date
) {
}