package com.talentsync.job.repository;

import com.talentsync.job.entity.Job;
import com.talentsync.job.enums.JobStatus;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;

public interface JobRepository extends JpaRepository<Job, Long> {

    Page<Job> findByStatus(
            JobStatus status,
            Pageable p);

    Page<Job> findByRecruiterId(
            Long id,
            Pageable p);

    Page<Job> findByStatusAndRoleContainingIgnoreCaseAndLocationContainingIgnoreCaseAndCompanyNameContainingIgnoreCase(
            JobStatus status,
            String role,
            String location,
            String company,
            Pageable p);

    long countByStatus(JobStatus status);
}