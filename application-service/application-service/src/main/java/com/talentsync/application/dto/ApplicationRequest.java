package com.talentsync.application.dto;
import jakarta.validation.constraints.*; import java.time.*; import com.talentsync.application.enums.*; public record ApplicationRequest(@NotNull @Positive Long jobId, @NotBlank @Size(max=2048) @Pattern(regexp="https?://[^\\s]+") String resumeLink, @Size(max=10000) String coverLetter) {}
