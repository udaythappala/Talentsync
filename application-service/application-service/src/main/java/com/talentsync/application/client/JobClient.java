package com.talentsync.application.client;
import org.springframework.cloud.openfeign.FeignClient; import org.springframework.web.bind.annotation.*; import com.talentsync.application.dto.*; @FeignClient(name="job-service") public interface JobClient { @GetMapping("/internal/jobs/{jobId}") JobResponse get(@PathVariable("jobId") Long id); }
