package com.talentsync.auth.controller;

import com.talentsync.auth.dto.*;
import com.talentsync.auth.enums.Role;
import com.talentsync.auth.service.AuthService;
import com.talentsync.auth.service.AdminService;
import com.talentsync.auth.security.AuthenticatedUser;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;
    private final AdminService adminService;

    public AuthController(
            AuthService service,
            AdminService adminService) {

        this.service = service;
        this.adminService = adminService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest req) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.register(req));
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest req) {

        return service.login(req);
    }

    @GetMapping("/me")
    public UserResponse me(
            @AuthenticationPrincipal AuthenticatedUser user) {

        return service.getCurrentUser(user);
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<UserResponse> getAllUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return adminService.getAllUsers(role, page, size);
    }

    @GetMapping("/admin/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUserById(
            @PathVariable Long id) {

        return adminService.getUserById(id);
    }

    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Long> getStatistics() {

        return adminService.getStatistics();
    }
}