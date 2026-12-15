package org.example.backend.service;

import lombok.RequiredArgsConstructor;
import org.example.backend.exception.ConflictException;
import org.example.backend.exception.NotFoundException;
import org.example.backend.model.Role;
import org.example.backend.repository.CourseRepository;
import org.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public void deleteTeacher(String id) {
        boolean isTeacher = userRepository.findById(id)
                .map(user -> user.role() == Role.TEACHER)
                .orElse(false);

        if (!isTeacher) {
            throw new NotFoundException("Lehrkraft mit ID " + id + " nicht gefunden");
        }
        if (courseRepository.existsByTeacherId(id)) {
            throw new ConflictException("Diese Lehrkraft hat noch Kurse. Bitte zuerst die Kurse löschen oder neu zuweisen.");
        }
        userRepository.deleteById(id);
    }
}