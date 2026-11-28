package com.talentsync.auth.service;

import com.talentsync.auth.dto.UserResponse;
import com.talentsync.auth.entity.User;
import com.talentsync.auth.enums.Role;
import com.talentsync.auth.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AdminService {

    private final UserRepository repo;

    public AdminService(UserRepository repo) {
        this.repo = repo;
    }

    public Page<UserResponse> getAllUsers(
            Role role, int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters");
        }

        var pageable = PageRequest.of(
                page,
                size,
                Sort.by("userId").descending()
        );

        Page<User> users;

        if (role == null) {
            users = repo.findAll(pageable);
        } else {
            users = repo.findByRole(role, pageable);
        }

        return users.map(this::toResponse);
    }

    public UserResponse getUserById(Long id) {

        User user = repo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"));

        return toResponse(user);
    }

    public Map<String, Long> getStatistics() {

        return Map.of(
                "totalUsers", repo.count(),
                "totalCandidates",
                    repo.countByRole(Role.CANDIDATE),
                "totalRecruiters",
                    repo.countByRole(Role.RECRUITER),
                "totalAdmins",
                    repo.countByRole(Role.ADMIN)
        );
    }

    private UserResponse toResponse(User user) {

        return new UserResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }
}