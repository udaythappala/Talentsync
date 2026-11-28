package com.talentsync.recruitment.controller;

import com.talentsync.recruitment.dto.*;
import com.talentsync.recruitment.service.*;
import com.talentsync.recruitment.security.*;
import com.talentsync.recruitment.enums.InterviewStatus;
import com.talentsync.recruitment.enums.FinalStatus;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/recruitment")
public class RecruitmentController {

    private final RecruitmentService service;

    public RecruitmentController(RecruitmentService service) {

        this.service = service;
    }

    @GetMapping
    public Page<RecruitmentResponse> all(
            @AuthenticationPrincipal AuthenticatedUser u,
            Pageable p) {

        return service.getRecruiterRecruitments(u, p);
    }

    @GetMapping("/my-recruitments")
    public Page<RecruitmentResponse> mine(
            @AuthenticationPrincipal AuthenticatedUser u,
            Pageable p) {

        return service.getCandidateRecruitments(u, p);
    }

    @GetMapping("/{id}")
    public RecruitmentResponse get(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.getRecruitmentById(id, u);
    }

    @GetMapping("/application/{id}")
    public RecruitmentResponse byApplication(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.getRecruitmentByApplicationId(id, u);
    }

    @PostMapping("/{id}/schedule")
    public RecruitmentResponse schedule(
            @PathVariable Long id,
            @Valid @RequestBody InterviewRequest q,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.scheduleInterview(id, q, u, false);
    }

    @PutMapping("/{id}/reschedule")
    public RecruitmentResponse reschedule(
            @PathVariable Long id,
            @Valid @RequestBody InterviewRequest q,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.scheduleInterview(id, q, u, true);
    }

    @PatchMapping("/{id}/interview-status")
    public RecruitmentResponse interview(
            @PathVariable Long id,
            @Valid @RequestBody InterviewStatusRequest q,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.updateInterviewStatus(id, q, u);
    }

    @PatchMapping("/{id}/final-status")
    public RecruitmentResponse decision(
            @PathVariable Long id,
            @Valid @RequestBody FinalStatusRequest q,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.updateFinalStatus(id, q, u);
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<RecruitmentResponse> adminAllRecruitments(
            @RequestParam(required = false)
            InterviewStatus interviewStatus,

            @RequestParam(required = false)
            FinalStatus finalStatus,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return service.getAdminRecruitments(
                interviewStatus,
                finalStatus,
                page,
                size);
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RecruitmentResponse adminRecruitmentById(
            @PathVariable Long id) {

        return service.getAdminRecruitmentById(id);
    }

    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Long> adminRecruitmentStatistics() {

        return service.getAdminRecruitmentStatistics();
    }
}