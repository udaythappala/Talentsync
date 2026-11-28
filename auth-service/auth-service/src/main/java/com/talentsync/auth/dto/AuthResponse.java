package com.talentsync.auth.dto;
import jakarta.validation.constraints.*;
import com.talentsync.auth.enums.Role;
public record AuthResponse(String token,String tokenType,Long userId,String fullName,String email,Role role,long expiresIn) {}
