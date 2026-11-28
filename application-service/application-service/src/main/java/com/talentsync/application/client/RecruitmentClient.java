package com.talentsync.application.client;
import org.springframework.cloud.openfeign.FeignClient; import org.springframework.web.bind.annotation.*; import com.talentsync.application.dto.*; @FeignClient(name="recruitment-service") public interface RecruitmentClient { @PostMapping("/internal/recruitment") RecruitmentResponse create(@RequestBody RecruitmentRequest request); }
