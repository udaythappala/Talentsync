package com.talentsync.application.repository;

import com.talentsync.application.entity.*;
import com.talentsync.application.enums.ApplicationStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;

public interface ApplicationRepository
        extends JpaRepository<JobApplication, Long> {

    boolean existsByJobIdAndCandidateId(
            Long jobId,
            Long candidateId);

    Page<JobApplication> findByCandidateId(
            Long id,
            Pageable p);

    Page<JobApplication> findByRecruiterId(
            Long id,
            Pageable p);

    Page<JobApplication> findByJobIdAndRecruiterId(
            Long job,
            Long recruiter,
            Pageable p);

    Page<JobApplication> findByStatus(
            ApplicationStatus status,
            Pageable p);

    long countByStatus(ApplicationStatus status);
}