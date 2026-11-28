package com.talentsync.job.controller;

import com.talentsync.job.dto.*;
import com.talentsync.job.enums.JobStatus;
import com.talentsync.job.service.JobService;
import com.talentsync.job.security.AuthenticatedUser;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.*;
import org.springframework.http.*;

import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService service;

    public JobController(JobService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<JobResponse> create(
            @Valid @RequestBody JobRequest r,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return ResponseEntity.status(201)
                .body(service.createJob(r, u));
    }

    @GetMapping
    public Page<JobResponse> all(Pageable p) {

        return service.getAllOpenJobs(p);
    }

    @GetMapping("/{id}")
    public JobResponse get(
            @PathVariable long id,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.getJobById(id, u);
    }

    @GetMapping("/search")
    public Page<JobResponse> search(
            @RequestParam(defaultValue = "") String role,
            @RequestParam(defaultValue = "") String location,
            @RequestParam(defaultValue = "") String companyName,
            Pageable p) {

        return service.searchJobs(
                role, location, companyName, p);
    }

    @GetMapping("/my-jobs")
    @PreAuthorize("hasRole('RECRUITER')")
    public Page<JobResponse> mine(
            @AuthenticationPrincipal AuthenticatedUser u,
            Pageable p) {

        return service.getRecruiterJobs(u, p);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    public JobResponse update(
            @PathVariable long id,
            @Valid @RequestBody JobRequest r,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.updateJob(id, r, u);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('RECRUITER')")
    public JobResponse status(
            @PathVariable long id,
            @Valid @RequestBody JobStatusRequest r,
            @AuthenticationPrincipal AuthenticatedUser u) {

        return service.updateJobStatus(id, r.status(), u);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void close(
            @PathVariable long id,
            @AuthenticationPrincipal AuthenticatedUser u) {

        service.closeJob(id, u);
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<JobResponse> adminAllJobs(
            @RequestParam(required = false) JobStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return service.getAdminJobs(status, page, size);
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public JobResponse adminJobById(
            @PathVariable long id) {

        return service.getAdminJobById(id);
    }

    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Long> adminJobStatistics() {

        return service.getAdminJobStatistics();
    }
}