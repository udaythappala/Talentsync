package com.talentsync.job.service;

import com.talentsync.job.entity.Job;
import com.talentsync.job.dto.*;
import com.talentsync.job.enums.JobStatus;
import com.talentsync.job.repository.JobRepository;
import com.talentsync.job.security.AuthenticatedUser;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@Transactional
public class JobService {

    private final JobRepository repo;

    public JobService(JobRepository repo) {
        this.repo = repo;
    }

    private Job find(long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job not found"));
    }

    private boolean owns(Job j, AuthenticatedUser u) {
        return u != null
                && "RECRUITER".equals(u.role())
                && j.getRecruiterId() == u.userId();
    }

    private Job owned(long id, AuthenticatedUser u) {
        Job j = find(id);

        if (!owns(j, u)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Not job owner");
        }

        return j;
    }

    private void copy(Job j, JobRequest r) {
        j.setCompanyName(r.companyName());
        j.setRole(r.role());
        j.setDescription(r.description());
        j.setLocation(r.location());
        j.setRequiredSkills(r.requiredSkills());
        j.setExperience(r.experience());
        j.setSalary(r.salary());
        j.setVacancies(r.vacancies());
        j.setUpdatedAt(LocalDateTime.now());
    }

    public JobResponse createJob(
            JobRequest r, AuthenticatedUser u) {

        Job j = new Job();

        copy(j, r);

        j.setRecruiterId(u.userId());
        j.setStatus(JobStatus.OPEN);
        j.setCreatedAt(LocalDateTime.now());

        return JobResponse.from(repo.save(j));
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> getAllOpenJobs(Pageable p) {

        return repo.findByStatus(JobStatus.OPEN, p)
                .map(JobResponse::from);
    }

    @Transactional(readOnly = true)
    public JobResponse getJobById(
            long id, AuthenticatedUser u) {

        Job j = find(id);

        if (j.getStatus() != JobStatus.OPEN && !owns(j, u)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Job not found");
        }

        return JobResponse.from(j);
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> getRecruiterJobs(
            AuthenticatedUser u, Pageable p) {

        return repo.findByRecruiterId(u.userId(), p)
                .map(JobResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> searchJobs(
            String role,
            String location,
            String company,
            Pageable p) {

        return repo
                .findByStatusAndRoleContainingIgnoreCaseAndLocationContainingIgnoreCaseAndCompanyNameContainingIgnoreCase(
                        JobStatus.OPEN,
                        role,
                        location,
                        company,
                        p)
                .map(JobResponse::from);
    }

    public JobResponse updateJob(
            long id,
            JobRequest r,
            AuthenticatedUser u) {

        Job j = owned(id, u);

        if (j.getStatus() == JobStatus.CLOSED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Job closed");
        }

        copy(j, r);

        return JobResponse.from(repo.save(j));
    }

    public JobResponse updateJobStatus(
            long id,
            JobStatus status,
            AuthenticatedUser u) {

        Job j = owned(id, u);

        if (j.getStatus() == JobStatus.CLOSED
                && status != JobStatus.CLOSED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Closed job is terminal");
        }

        j.setStatus(status);
        j.setUpdatedAt(LocalDateTime.now());

        return JobResponse.from(repo.save(j));
    }

    public void closeJob(
            long id, AuthenticatedUser u) {

        updateJobStatus(id, JobStatus.CLOSED, u);
    }

    @Transactional(readOnly = true)
    public InternalJobResponse getInternalJobDetails(long id) {

        Job j = find(id);

        return new InternalJobResponse(
                j.getJobId(),
                j.getRecruiterId(),
                j.getStatus(),
                j.getRole(),
                j.getCompanyName());
    }

    @Transactional(readOnly = true)
    public Page<JobResponse> getAdminJobs(
            JobStatus status,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("jobId").descending());

        if (status == null) {
            return repo.findAll(pageable)
                    .map(JobResponse::from);
        }

        return repo.findByStatus(status, pageable)
                .map(JobResponse::from);
    }

    @Transactional(readOnly = true)
    public JobResponse getAdminJobById(long id) {

        return JobResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getAdminJobStatistics() {

        return Map.of(
                "totalJobs", repo.count(),
                "openJobs", repo.countByStatus(JobStatus.OPEN),
                "closedJobs", repo.countByStatus(JobStatus.CLOSED),
                "onHoldJobs", repo.countByStatus(JobStatus.ON_HOLD)
        );
    }
}