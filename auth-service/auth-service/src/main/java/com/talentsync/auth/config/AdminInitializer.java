package com.talentsync.auth.config;

import com.talentsync.auth.entity.User;
import com.talentsync.auth.enums.Role;
import com.talentsync.auth.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Component
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository repo;//Bittu
    private final PasswordEncoder encoder;

    @Value("${admin.bootstrap.enabled:false}")
    private boolean enabled;

    @Value("${admin.full-name:TalentSync Administrator}")
    private String fullName;

    @Value("${admin.email:}")
    private String email;

    @Value("${admin.password:}")
    private String password;

    public AdminInitializer(
            UserRepository repo,
            PasswordEncoder encoder) {

        this.repo = repo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {

        if (!enabled) {
            return;
        }

        String normalizedEmail =
                email.strip().toLowerCase(Locale.ROOT);

        if (!normalizedEmail.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalStateException(
                    "Valid admin email is required");
        }

        var existingUser =
                repo.findByEmailIgnoreCase(normalizedEmail);

        if (existingUser.isPresent()) {

            if (existingUser.get().getRole() != Role.ADMIN) {

                throw new IllegalStateException(
                        "Admin email belongs to a non-admin account");
            }

            System.out.println(
                    "Admin account already exists");

            return;
        }

        if (repo.existsByRole(Role.ADMIN)) {

            throw new IllegalStateException(
                    "An admin account already exists");
        }

        if (fullName.isBlank() || fullName.length() > 150
                || normalizedEmail.length() > 254
                || password.isBlank()
                || password.length() < 8
                || password.getBytes(
                        StandardCharsets.UTF_8).length > 72) {

            throw new IllegalStateException(
                    "Invalid admin bootstrap configuration");
        }

        User admin = new User();

        admin.setFullName(fullName.strip());
        admin.setEmail(normalizedEmail);
        admin.setPassword(encoder.encode(password));
        admin.setRole(Role.ADMIN);

        repo.saveAndFlush(admin);

        System.out.println(
                "Admin account created successfully");
    }
}