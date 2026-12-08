package org.example.backend.controller;

import lombok.RequiredArgsConstructor;
import org.example.backend.dto.UserResponse;
import org.example.backend.model.Role;
import org.example.backend.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @GetMapping
    public List<UserResponse> getUsersByRole(@RequestParam Role role) {
        return userService.getUsersByRole(role);
    }
}