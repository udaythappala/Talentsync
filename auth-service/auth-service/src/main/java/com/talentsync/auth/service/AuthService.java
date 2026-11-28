package com.talentsync.auth.service;

import com.talentsync.auth.dto.*;
import com.talentsync.auth.entity.User;
import com.talentsync.auth.enums.Role;
import com.talentsync.auth.repository.UserRepository;
import com.talentsync.auth.security.*;
import com.talentsync.auth.exception.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class AuthService {

    private static final Logger logger =
            LoggerFactory.getLogger(AuthService.class);

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager manager;
    private final JwtUtil jwt;
    private final String code;
    private final EmailService emailService;

    public AuthService(
            UserRepository repo,
            PasswordEncoder encoder,
            AuthenticationManager manager,
            JwtUtil jwt,
            EmailService emailService,
            @Value("${recruiter.registration.code}") String code) {

        this.repo = repo;
        this.encoder = encoder;
        this.manager = manager;
        this.jwt = jwt;
        this.emailService = emailService;
        this.code = code;

        if (code.isBlank()) {

            throw new IllegalArgumentException(
                    "Recruiter registration code must not be blank");
        }
    }

    private String normalize(String email) {

        return email.strip().toLowerCase(Locale.ROOT);
    }

    private void checkPassword(String password) {

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new InvalidRegistrationException(
                    "Password exceeds 72 UTF-8 bytes");
        }
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {

        if (req.role() != Role.CANDIDATE
                && req.role() != Role.RECRUITER) {

            throw new InvalidRegistrationException(
                    "Public registration is allowed only for CANDIDATE and RECRUITER");
        }

        checkPassword(req.password());

        String email = normalize(req.email());

        if (req.role() == Role.RECRUITER
                && (req.recruiterRegistrationCode() == null
                || !MessageDigest.isEqual(
                        code.getBytes(StandardCharsets.UTF_8),
                        req.recruiterRegistrationCode()
                                .getBytes(StandardCharsets.UTF_8)))) {

            throw new InvalidRegistrationException(
                    "Invalid recruiter registration code");
        }

        if (repo.existsByEmailIgnoreCase(email)) {

            throw new DuplicateResourceException(
                    "Email already registered");
        }

        User u = new User();

        u.setEmail(email);
        u.setFullName(req.fullName().strip());
        u.setRole(req.role());
        u.setPassword(encoder.encode(req.password()));

        User savedUser = repo.saveAndFlush(u);

        AuthResponse authResponse = response(savedUser);

        sendEmailAfterCommit(savedUser);

        return authResponse;
    }

    private void sendEmailAfterCommit(User user) {

        String email = user.getEmail();
        String fullName = user.getFullName();
        String role = user.getRole().name();

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCommit() {

                                try {

                                    emailService.sendRegistrationEmail(
                                            email,
                                            fullName,
                                            role);

                                } catch (RuntimeException e) {

                                    logger.warn(
                                            "Unable to queue registration email for role: {}. Reason: {}",
                                            role,
                                            e.getClass().getSimpleName());
                                }
                            }
                        });
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {

        checkPassword(req.password());

        String email = normalize(req.email());

        manager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        req.password()
                )
        );

        User u = repo.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid credentials"));

        return response(u);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(
            AuthenticatedUser principal) {

        User u = repo.findById(principal.userId())
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Unknown user"));

        return new UserResponse(
                u.getUserId(),
                u.getFullName(),
                u.getEmail(),
                u.getRole()
        );
    }

    private AuthResponse response(User u) {

        return new AuthResponse(
                jwt.generateToken(u),
                "Bearer",
                u.getUserId(),
                u.getFullName(),
                u.getEmail(),
                u.getRole(),
                jwt.expiresIn()
        );
    }
}