package com.talentsync.auth.dto;
import jakarta.validation.constraints.*;
import com.talentsync.auth.enums.Role;
public record LoginRequest(@NotBlank @Email @Size(max=254) String email, @NotBlank @Size(max=72) String password) {}
