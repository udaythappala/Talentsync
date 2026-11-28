package com.talentsync.application.dto;
import jakarta.validation.constraints.*; import java.time.*; import com.talentsync.application.enums.*; public record InternalApplicationResponse(Long applicationId,Long jobId,Long candidateId,Long recruiterId,ApplicationStatus status) {}
