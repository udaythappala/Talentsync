package com.talentsync.job.controller;
import com.talentsync.job.dto.InternalJobResponse; import com.talentsync.job.service.JobService; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/internal/jobs") public class InternalJobController {private final JobService service;public InternalJobController(JobService service){this.service=service;} @GetMapping("/{id}") public InternalJobResponse get(@PathVariable long id){return service.getInternalJobDetails(id);}}
