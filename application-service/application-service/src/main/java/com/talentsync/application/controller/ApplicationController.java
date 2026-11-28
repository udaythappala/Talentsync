package com.talentsync.application.controller;

import com.talentsync.application.dto.*;
import com.talentsync.application.security.*;
import com.talentsync.application.service.*;
import com.talentsync.application.enums.ApplicationStatus;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.*;
import org.springframework.http.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse submit(
            @Valid @RequestBody ApplicationRequest r,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.submitApplication(r, u);
    }

    @GetMapping("/my-applications")
    public Page<ApplicationResponse> mine(
            @AuthenticationPrincipal AuthenticatedUser u,
            Pageable p) {

        return service.getMyApplications(u, p);
    }

    @GetMapping("/my-job-applications")
    public Page<ApplicationResponse> recruiter(
            @AuthenticationPrincipal AuthenticatedUser u,
            Pageable p) {

        return service.getRecruiterApplications(u, p);
    }

    @GetMapping("/{id}")
    public ApplicationResponse get(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.getApplicationById(id, u);
    }

    @GetMapping("/job/{id}")
    public Page<ApplicationResponse> job(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser u,
            Pageable p) {

        return service.getApplicationsByJobId(id, u, p);
    }

    @PatchMapping("/{id}/status")
    public ApplicationResponse status(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusRequest r,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.updateApplicationStatus(
                id, r.status(), u);
    }

    @PatchMapping("/{id}/withdraw")
    public ApplicationResponse withdraw(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.withdrawApplication(id, u);
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<ApplicationResponse> adminAllApplications(
            @RequestParam(required = false)
            ApplicationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return service.getAdminApplications(
                status, page, size);
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApplicationResponse adminApplicationById(
            @PathVariable Long id) {

        return service.getAdminApplicationById(id);
    }

    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Long> adminApplicationStatistics() {

        return service.getAdminApplicationStatistics();
    }
}