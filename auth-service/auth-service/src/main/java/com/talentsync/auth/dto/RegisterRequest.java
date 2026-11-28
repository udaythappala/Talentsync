package com.talentsync.auth.dto;

import jakarta.validation.constraints.*;
import com.talentsync.auth.enums.Role;

public record RegisterRequest(

    @NotBlank
    @Size(max = 150)
    String fullName,

    @NotBlank
    @Email
    @Size(max = 254)
    String email,

    @NotBlank
    @Size(min = 8, max = 72)
    String password,

    @NotNull
    Role role,

    String recruiterRegistrationCode

) {

    @AssertTrue(
        message = "Public registration is allowed only for CANDIDATE and RECRUITER"
    )
    public boolean isPublicRoleAllowed() {
        return role == Role.CANDIDATE
                || role == Role.RECRUITER;
    }
}