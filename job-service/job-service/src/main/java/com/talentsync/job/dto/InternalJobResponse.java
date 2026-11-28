package com.talentsync.job.dto;
import com.talentsync.job.enums.JobStatus; public record InternalJobResponse(Long jobId,Long recruiterId,JobStatus status,String role,String companyName) {}
