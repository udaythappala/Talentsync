package com.talentsync.auth.repository;

import com.talentsync.auth.entity.User;
import com.talentsync.auth.enums.Role;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    Page<User> findByRole(Role role, Pageable pageable);

    long countByRole(Role role);

    boolean existsByRole(Role role);
}