package com.talentsync.application.dto;
import jakarta.validation.constraints.*; import java.time.*; import com.talentsync.application.enums.*; public record JobResponse(Long jobId,Long recruiterId,String status,String role,String companyName) {}
