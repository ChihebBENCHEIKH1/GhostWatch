package com.ghostwatch.incident.controller;

import com.ghostwatch.incident.model.Role;
import com.ghostwatch.incident.model.User;
import com.ghostwatch.incident.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<UserDto>> getAll() {
        var users = userRepository.findAll().stream()
                .map(u -> new UserDto(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name()))
                .toList();
        return ResponseEntity.ok(users);
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> updateRole(@PathVariable Long id, @RequestBody RoleUpdateRequest request) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setRole(Role.valueOf(request.role()));
        userRepository.save(user);
        return ResponseEntity.ok(new UserDto(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name()));
    }

    public record UserDto(Long id, String fullName, String email, String role) {}
    public record RoleUpdateRequest(String role) {}
}
