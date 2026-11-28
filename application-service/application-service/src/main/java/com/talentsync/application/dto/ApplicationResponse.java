package com.talentsync.application.dto;
import jakarta.validation.constraints.*; import java.time.*; import com.talentsync.application.enums.*; public record ApplicationResponse(Long applicationId,Long jobId,Long candidateId,Long recruiterId,String resumeLink,String coverLetter,ApplicationStatus status,LocalDateTime appliedAt,LocalDateTime updatedAt) {}
