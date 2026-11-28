package com.talentsync.job.dto;
import jakarta.validation.constraints.NotNull; import com.talentsync.job.enums.JobStatus; public record JobStatusRequest(@NotNull JobStatus status) {}
