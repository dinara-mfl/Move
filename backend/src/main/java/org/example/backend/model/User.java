package org.example.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("users")
public record User(
        @Id String id,
        String firstName,
        String lastName,
        String email,
        String passwordHash,
        Role role,
        Instant createdAt
) {
}