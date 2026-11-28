package com.talentsync.job.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal;
public record JobRequest(@NotBlank @Size(max=255) String companyName,@NotBlank @Size(max=255) String role,@NotBlank @Size(max=10000) String description,@NotBlank @Size(max=255) String location,@NotBlank @Size(max=2000) String requiredSkills,@NotBlank @Size(max=255) String experience,@DecimalMin("0") @Digits(integer=17,fraction=2) BigDecimal salary,@NotNull @Positive Integer vacancies) {}
