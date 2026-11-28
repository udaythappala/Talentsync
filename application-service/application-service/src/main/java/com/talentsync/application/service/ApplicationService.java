package com.talentsync.application.service;

import com.talentsync.application.entity.*;
import com.talentsync.application.enums.*;
import com.talentsync.application.dto.*;
import com.talentsync.application.repository.*;
import com.talentsync.application.client.*;
import com.talentsync.application.security.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.*;

@Service
public class ApplicationService {

    private final ApplicationRepository repo;
    private final OutboxRepository outbox;
    private final JobClient jobs;

    public ApplicationService(
            ApplicationRepository repo,
            OutboxRepository outbox,
            JobClient jobs) {

        this.repo = repo;
        this.outbox = outbox;
        this.jobs = jobs;
    }

    private ResponseStatusException err(
            HttpStatus s, String m) {

        return new ResponseStatusException(s, m);
    }

    private JobApplication find(Long id) {

        return repo.findById(id)
                .orElseThrow(() -> err(
                        HttpStatus.NOT_FOUND,
                        "Application not found"));
    }

    private void role(AuthenticatedUser u, String r) {

        if (!r.equals(u.role())) {
            throw err(HttpStatus.FORBIDDEN, "Forbidden");
        }
    }

    private void owner(
            JobApplication a, AuthenticatedUser u) {

        if (!(u.role().equals("RECRUITER")
                ? a.getRecruiterId()
                : a.getCandidateId()).equals(u.userId())) {

            throw err(HttpStatus.FORBIDDEN, "Forbidden");
        }
    }

    private JobResponse job(Long id) {

        try {
            return jobs.get(id);

        } catch (feign.FeignException.NotFound e) {

            throw err(
                    HttpStatus.NOT_FOUND,
                    "Job not found");

        } catch (RuntimeException e) {

            throw err(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Job service unavailable");
        }
    }

    private ApplicationResponse map(JobApplication a) {

        return new ApplicationResponse(
                a.getApplicationId(),
                a.getJobId(),
                a.getCandidateId(),
                a.getRecruiterId(),
                a.getResumeLink(),
                a.getCoverLetter(),
                a.getStatus(),
                a.getAppliedAt(),
                a.getUpdatedAt());
    }

    @Transactional
    public ApplicationResponse submitApplication(
            ApplicationRequest r,
            AuthenticatedUser u) {

        role(u, "CANDIDATE");

        try {
            var uri = java.net.URI.create(r.resumeLink());

            if (uri.getHost() == null
                    || uri.getUserInfo() != null
                    || !("http".equals(uri.getScheme())
                    || "https".equals(uri.getScheme()))) {

                throw new IllegalArgumentException();
            }

        } catch (IllegalArgumentException e) {

            throw err(
                    HttpStatus.BAD_REQUEST,
                    "Invalid resume URL");
        }

        var j = job(r.jobId());

        if (!"OPEN".equals(j.status())) {

            throw err(
                    HttpStatus.CONFLICT,
                    "Job is not open");
        }

        if (repo.existsByJobIdAndCandidateId(
                r.jobId(), u.userId())) {

            throw err(
                    HttpStatus.CONFLICT,
                    "Already applied");
        }

        var a = new JobApplication();

        a.setJobId(r.jobId());
        a.setCandidateId(u.userId());
        a.setRecruiterId(j.recruiterId());
        a.setResumeLink(r.resumeLink());
        a.setCoverLetter(r.coverLetter());
        a.setStatus(ApplicationStatus.APPLIED);

        return map(repo.saveAndFlush(a));
    }

    public Page<ApplicationResponse> getMyApplications(
            AuthenticatedUser u,
            Pageable p) {

        role(u, "CANDIDATE");

        return repo.findByCandidateId(u.userId(), p)
                .map(this::map);
    }

    public Page<ApplicationResponse> getRecruiterApplications(
            AuthenticatedUser u,
            Pageable p) {

        role(u, "RECRUITER");

        return repo.findByRecruiterId(u.userId(), p)
                .map(this::map);
    }

    public Page<ApplicationResponse> getApplicationsByJobId(
            Long id,
            AuthenticatedUser u,
            Pageable p) {

        role(u, "RECRUITER");

        if (!job(id).recruiterId().equals(u.userId())) {

            throw err(
                    HttpStatus.FORBIDDEN,
                    "Forbidden");
        }

        return repo.findByJobIdAndRecruiterId(
                id, u.userId(), p)
                .map(this::map);
    }

    public ApplicationResponse getApplicationById(
            Long id,
            AuthenticatedUser u) {

        var a = find(id);

        owner(a, u);

        return map(a);
    }

    @Transactional
    public ApplicationResponse updateApplicationStatus(
            Long id,
            ApplicationStatus status,
            AuthenticatedUser u) {

        role(u, "RECRUITER");

        var a = find(id);

        owner(a, u);

        if (status == ApplicationStatus.WITHDRAWN) {

            throw err(
                    HttpStatus.CONFLICT,
                    "Invalid recruiter status");
        }

        ApplicationStatusValidator.initial(
                a.getStatus(), status);

        a.setStatus(status);

        if (status == ApplicationStatus.SHORTLISTED) {

            var e = new ApplicationOutboxEvent();

            e.setEventId(UUID.randomUUID().toString());
            e.setApplicationId(id);
            e.setEventType("CREATE_RECRUITMENT");
            e.setPayload(id.toString());
            e.setStatus(OutboxStatus.PENDING);
            e.setCreatedAt(LocalDateTime.now());
            e.setNextAttemptAt(LocalDateTime.now());

            outbox.save(e);
        }

        return map(repo.saveAndFlush(a));
    }

    @Transactional
    public ApplicationResponse withdrawApplication(
            Long id,
            AuthenticatedUser u) {

        role(u, "CANDIDATE");

        var a = find(id);

        owner(a, u);

        ApplicationStatusValidator.initial(
                a.getStatus(),
                ApplicationStatus.WITHDRAWN);

        a.setStatus(ApplicationStatus.WITHDRAWN);

        return map(repo.saveAndFlush(a));
    }

    public InternalApplicationResponse
            getInternalApplicationDetails(Long id) {

        var a = find(id);

        return new InternalApplicationResponse(
                id,
                a.getJobId(),
                a.getCandidateId(),
                a.getRecruiterId(),
                a.getStatus());
    }

    @Transactional
    public void synchronizeRecruitmentStatus(
            Long id,
            RecruitmentStatusEvent e) {

        var a = find(id);

        if (e.eventSequence()
                <= a.getLastRecruitmentEventSequence()) {

            return;
        }

        if (e.eventSequence()
                != a.getLastRecruitmentEventSequence() + 1) {

            throw err(
                    HttpStatus.CONFLICT,
                    "Event sequence gap");
        }

        ApplicationStatusValidator.recruitment(
                a.getStatus(), e.status());

        a.setStatus(e.status());

        a.setLastRecruitmentEventSequence(
                e.eventSequence());

        repo.saveAndFlush(a);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getAdminApplications(
            ApplicationStatus status,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw err(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("applicationId").descending());

        if (status == null) {

            return repo.findAll(pageable)
                    .map(this::map);
        }

        return repo.findByStatus(status, pageable)
                .map(this::map);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getAdminApplicationById(
            Long id) {

        return map(find(id));
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getAdminApplicationStatistics() {

        return Map.of(
                "totalApplications",
                repo.count(),

                "applied",
                repo.countByStatus(ApplicationStatus.APPLIED),

                "shortlisted",
                repo.countByStatus(ApplicationStatus.SHORTLISTED),

                "interviewScheduled",
                repo.countByStatus(
                        ApplicationStatus.INTERVIEW_SCHEDULED),

                "interviewCompleted",
                repo.countByStatus(
                        ApplicationStatus.INTERVIEW_COMPLETED),

                "selected",
                repo.countByStatus(ApplicationStatus.SELECTED),

                "rejected",
                repo.countByStatus(ApplicationStatus.REJECTED),

                "offered",
                repo.countByStatus(ApplicationStatus.OFFERED),

                "withdrawn",
                repo.countByStatus(ApplicationStatus.WITHDRAWN)
        );
    }
}