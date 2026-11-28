package com.talentsync.recruitment.service;

import com.talentsync.recruitment.entity.*;
import com.talentsync.recruitment.enums.*;
import com.talentsync.recruitment.dto.*;
import com.talentsync.recruitment.repository.*;
import com.talentsync.recruitment.client.*;
import com.talentsync.recruitment.security.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.*;

@Service
public class RecruitmentService {

    private final RecruitmentRepository repo;
    private final OutboxRepository outbox;
    private final ApplicationClient client;

    public RecruitmentService(
            RecruitmentRepository repo,
            OutboxRepository outbox,
            ApplicationClient client) {

        this.repo = repo;
        this.outbox = outbox;
        this.client = client;
    }

    private ResponseStatusException err(
            HttpStatus s, String m) {

        return new ResponseStatusException(s, m);
    }

    private Recruitment find(Long id) {

        return repo.findById(id)
                .orElseThrow(() -> err(
                        HttpStatus.NOT_FOUND,
                        "Recruitment not found"));
    }

    private void role(AuthenticatedUser u, String r) {

        if (!r.equals(u.role())) {

            throw err(
                    HttpStatus.FORBIDDEN,
                    "Forbidden");
        }
    }

    private void owner(
            Recruitment r,
            AuthenticatedUser u) {

        if (!(u.role().equals("RECRUITER")
                ? r.getRecruiterId()
                : r.getCandidateId()).equals(u.userId())) {

            throw err(
                    HttpStatus.FORBIDDEN,
                    "Forbidden");
        }
    }

    private RecruitmentResponse map(
            Recruitment r,
            boolean recruiter) {

        return new RecruitmentResponse(
                r.getRecruitmentId(),
                r.getApplicationId(),
                r.getCandidateId(),
                r.getRecruiterId(),
                r.getInterviewDate(),
                r.getInterviewMode(),
                r.getInterviewLink(),
                r.getInterviewLocation(),
                r.getInterviewerName(),
                r.getInterviewStatus(),
                recruiter ? r.getFeedback() : null,
                r.getFinalStatus(),
                r.getCreatedAt(),
                r.getUpdatedAt());
    }

    @Transactional
    public RecruitmentResponse createRecruitment(
            RecruitmentRequest req) {

        var existing = repo.findByApplicationId(
                req.applicationId());

        if (existing.isPresent()) {

            return map(existing.get(), true);
        }

        ApplicationResponse a;

        try {

            a = client.get(req.applicationId());

        } catch (RuntimeException e) {

            throw err(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Application service unavailable");
        }

        RecruitmentStatusValidator.require(
                "SHORTLISTED".equals(a.status()));

        var r = new Recruitment();

        r.setApplicationId(a.applicationId());
        r.setCandidateId(a.candidateId());
        r.setRecruiterId(a.recruiterId());
        r.setInterviewStatus(InterviewStatus.PENDING);
        r.setFinalStatus(FinalStatus.PENDING);
        r.setCreatedAt(LocalDateTime.now());
        r.setUpdatedAt(LocalDateTime.now());

        return map(repo.saveAndFlush(r), true);
    }

    public RecruitmentResponse getRecruitmentById(
            Long id,
            AuthenticatedUser u) {

        var r = find(id);

        owner(r, u);

        return map(r, u.role().equals("RECRUITER"));
    }

    public RecruitmentResponse getRecruitmentByApplicationId(
            Long id,
            AuthenticatedUser u) {

        var r = repo.findByApplicationId(id)
                .orElseThrow(() -> err(
                        HttpStatus.NOT_FOUND,
                        "Recruitment not found"));

        owner(r, u);

        return map(r, u.role().equals("RECRUITER"));
    }

    public Page<RecruitmentResponse> getRecruiterRecruitments(
            AuthenticatedUser u,
            Pageable p) {

        role(u, "RECRUITER");

        return repo.findByRecruiterId(u.userId(), p)
                .map(r -> map(r, true));
    }

    public Page<RecruitmentResponse> getCandidateRecruitments(
            AuthenticatedUser u,
            Pageable p) {

        role(u, "CANDIDATE");

        return repo.findByCandidateId(u.userId(), p)
                .map(r -> map(r, false));
    }

    private Recruitment editable(
            Long id,
            AuthenticatedUser u) {

        role(u, "RECRUITER");

        var r = find(id);

        owner(r, u);

        return r;
    }

    private RecruitmentResponse save(
            Recruitment r,
            String status) {

        r.setUpdatedAt(LocalDateTime.now());

        if (status != null) {

            r.setEventSequence(r.getEventSequence() + 1);

            var e = new RecruitmentOutboxEvent();

            e.setEventId(UUID.randomUUID().toString());
            e.setRecruitmentId(r.getRecruitmentId());
            e.setApplicationId(r.getApplicationId());
            e.setEventSequence(r.getEventSequence());
            e.setPayload(status);
            e.setStatus(OutboxStatus.PENDING);
            e.setCreatedAt(LocalDateTime.now());
            e.setNextAttemptAt(LocalDateTime.now());

            outbox.save(e);
        }

        return map(repo.saveAndFlush(r), true);
    }

    @Transactional
    public RecruitmentResponse scheduleInterview(
            Long id,
            InterviewRequest q,
            AuthenticatedUser u,
            boolean reschedule) {

        var r = editable(id, u);

        RecruitmentStatusValidator.require(
                r.getFinalStatus() == FinalStatus.PENDING
                && (reschedule
                ? (r.getInterviewStatus()
                        == InterviewStatus.SCHEDULED
                || r.getInterviewStatus()
                        == InterviewStatus.CANCELLED)
                : r.getInterviewStatus()
                        == InterviewStatus.PENDING));

        if (q.interviewDate() == null
                || !q.interviewDate().isAfter(
                        OffsetDateTime.now())) {

            throw err(
                    HttpStatus.BAD_REQUEST,
                    "Future date required");
        }

        if (q.interviewMode() == InterviewMode.ONLINE) {

            try {

                var uri = java.net.URI.create(
                        q.interviewLink() == null
                        ? ""
                        : q.interviewLink());

                if (uri.getHost() == null
                        || uri.getUserInfo() != null
                        || !("https".equals(uri.getScheme())
                        || "http".equals(uri.getScheme()))) {

                    throw new IllegalArgumentException();
                }

            } catch (IllegalArgumentException e) {

                throw err(
                        HttpStatus.BAD_REQUEST,
                        "Valid interview link required");
            }

        } else if (q.interviewLocation() == null
                || q.interviewLocation().isBlank()) {

            throw err(
                    HttpStatus.BAD_REQUEST,
                    "Interview location required");
        }

        r.setInterviewDate(q.interviewDate());
        r.setInterviewMode(q.interviewMode());

        r.setInterviewLink(
                q.interviewMode() == InterviewMode.ONLINE
                ? q.interviewLink()
                : null);

        r.setInterviewLocation(
                q.interviewMode() == InterviewMode.OFFLINE
                ? q.interviewLocation()
                : null);

        r.setInterviewerName(q.interviewerName());
        r.setInterviewStatus(InterviewStatus.SCHEDULED);

        return save(r, "INTERVIEW_SCHEDULED");
    }

    @Transactional
    public RecruitmentResponse updateInterviewStatus(
            Long id,
            InterviewStatusRequest q,
            AuthenticatedUser u) {

        var r = editable(id, u);

        RecruitmentStatusValidator.require(
                r.getFinalStatus() == FinalStatus.PENDING
                && r.getInterviewStatus()
                        == InterviewStatus.SCHEDULED
                && (q.interviewStatus()
                        == InterviewStatus.COMPLETED
                || q.interviewStatus()
                        == InterviewStatus.CANCELLED));

        r.setInterviewStatus(q.interviewStatus());
        r.setFeedback(q.feedback());

        return save(
                r,
                q.interviewStatus() == InterviewStatus.COMPLETED
                ? "INTERVIEW_COMPLETED"
                : null);
    }

    @Transactional
    public RecruitmentResponse updateFinalStatus(
            Long id,
            FinalStatusRequest q,
            AuthenticatedUser u) {

        var r = editable(id, u);

        RecruitmentStatusValidator.decision(
                r.getInterviewStatus(),
                r.getFinalStatus(),
                q.finalStatus());

        r.setFinalStatus(q.finalStatus());
        r.setFeedback(q.feedback());

        return save(r, q.finalStatus().name());
    }

    @Transactional(readOnly = true)
    public Page<RecruitmentResponse> getAdminRecruitments(
            InterviewStatus interviewStatus,
            FinalStatus finalStatus,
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
                Sort.by("recruitmentId").descending());

        if (interviewStatus != null
                && finalStatus != null) {

            return repo
                    .findByInterviewStatusAndFinalStatus(
                            interviewStatus,
                            finalStatus,
                            pageable)
                    .map(r -> map(r, true));
        }

        if (interviewStatus != null) {

            return repo.findByInterviewStatus(
                    interviewStatus, pageable)
                    .map(r -> map(r, true));
        }

        if (finalStatus != null) {

            return repo.findByFinalStatus(
                    finalStatus, pageable)
                    .map(r -> map(r, true));
        }

        return repo.findAll(pageable)
                .map(r -> map(r, true));
    }

    @Transactional(readOnly = true)
    public RecruitmentResponse getAdminRecruitmentById(
            Long id) {

        return map(find(id), true);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getAdminRecruitmentStatistics() {

        return Map.of(
                "totalRecruitments",
                repo.count(),

                "pendingInterviews",
                repo.countByInterviewStatus(
                        InterviewStatus.PENDING),

                "scheduledInterviews",
                repo.countByInterviewStatus(
                        InterviewStatus.SCHEDULED),

                "completedInterviews",
                repo.countByInterviewStatus(
                        InterviewStatus.COMPLETED),

                "cancelledInterviews",
                repo.countByInterviewStatus(
                        InterviewStatus.CANCELLED),

                "pendingDecisions",
                repo.countByFinalStatus(
                        FinalStatus.PENDING),

                "selected",
                repo.countByFinalStatus(
                        FinalStatus.SELECTED),

                "rejected",
                repo.countByFinalStatus(
                        FinalStatus.REJECTED),

                "offered",
                repo.countByFinalStatus(
                        FinalStatus.OFFERED)
        );
    }
}