package org.example.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.example.backend.model.DanceLevel;

import java.time.DayOfWeek;

public record CourseRequest(
        @NotBlank(message = "Titel darf nicht leer sein")
        @Size(max = 80, message = "Titel darf höchstens 80 Zeichen lang sein")
        String title,

        @NotBlank(message = "Tanzstil darf nicht leer sein")
        @Size(max = 40, message = "Tanzstil darf höchstens 40 Zeichen lang sein")
        String style,

        @NotNull(message = "Bitte wähle ein Level")
        DanceLevel level,

        @Size(max = 500, message = "Beschreibung darf höchstens 500 Zeichen lang sein")
        String description,

        @NotBlank(message = "Bitte wähle eine Lehrkraft")
        String teacherId,

        @NotNull(message = "Bitte wähle einen Wochentag")
        DayOfWeek weekday,

        @NotBlank(message = "Bitte gib eine Startzeit an")
        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Startzeit muss im Format HH:mm sein")
        String startTime,

        @NotNull(message = "Bitte gib eine Dauer an")
        @Min(value = 30, message = "Ein Kurs dauert mindestens 30 Minuten")
        @Max(value = 240, message = "Ein Kurs dauert höchstens 240 Minuten")
        Integer durationMinutes,

        @NotBlank(message = "Bitte gib einen Raum an")
        @Size(max = 40, message = "Raum darf höchstens 40 Zeichen lang sein")
        String room,

        @NotNull(message = "Bitte gib die maximale Teilnehmerzahl an")
        @Min(value = 1, message = "Mindestens 1 Platz")
        @Max(value = 50, message = "Höchstens 50 Plätze")
        Integer capacity
) {
}