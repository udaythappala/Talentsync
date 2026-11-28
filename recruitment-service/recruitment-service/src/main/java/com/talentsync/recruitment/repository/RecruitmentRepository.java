package com.talentsync.recruitment.repository;

import com.talentsync.recruitment.entity.*;
import com.talentsync.recruitment.enums.InterviewStatus;
import com.talentsync.recruitment.enums.FinalStatus;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;

import java.util.*;

public interface RecruitmentRepository
        extends JpaRepository<Recruitment, Long> {

    Optional<Recruitment> findByApplicationId(Long id);

    Page<Recruitment> findByRecruiterId(
            Long id,
            Pageable p);

    Page<Recruitment> findByCandidateId(
            Long id,
            Pageable p);

    Page<Recruitment> findByInterviewStatus(
            InterviewStatus interviewStatus,
            Pageable p);

    Page<Recruitment> findByFinalStatus(
            FinalStatus finalStatus,
            Pageable p);

    Page<Recruitment> findByInterviewStatusAndFinalStatus(
            InterviewStatus interviewStatus,
            FinalStatus finalStatus,
            Pageable p);

    long countByInterviewStatus(
            InterviewStatus interviewStatus);

    long countByFinalStatus(
            FinalStatus finalStatus);
}