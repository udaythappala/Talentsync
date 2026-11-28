package com.talentsync.application.entity;
import jakarta.persistence.*; import java.time.*; import com.talentsync.application.enums.*;
@Entity @Table(name="applications",uniqueConstraints=@UniqueConstraint(columnNames={"job_id","candidate_id"}),indexes={@Index(columnList="job_id"),@Index(columnList="candidate_id"),@Index(columnList="recruiter_id"),@Index(columnList="status")}) public class JobApplication {
 public JobApplication(){}
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long applicationId;
 public Long getApplicationId(){return applicationId;} public void setApplicationId(Long value){this.applicationId=value;}
 @Column(nullable=false) private Long jobId;
 public Long getJobId(){return jobId;} public void setJobId(Long value){this.jobId=value;}
 @Column(nullable=false) private Long candidateId;
 public Long getCandidateId(){return candidateId;} public void setCandidateId(Long value){this.candidateId=value;}
 @Column(nullable=false) private Long recruiterId;
 public Long getRecruiterId(){return recruiterId;} public void setRecruiterId(Long value){this.recruiterId=value;}
 @Column(nullable=false,length=2048) private String resumeLink;
 public String getResumeLink(){return resumeLink;} public void setResumeLink(String value){this.resumeLink=value;}
 @Column(length=10000) private String coverLetter;
 public String getCoverLetter(){return coverLetter;} public void setCoverLetter(String value){this.coverLetter=value;}
 @Enumerated(EnumType.STRING) @Column(nullable=false) private ApplicationStatus status;
 public ApplicationStatus getStatus(){return status;} public void setStatus(ApplicationStatus value){this.status=value;}
  private LocalDateTime appliedAt;
 public LocalDateTime getAppliedAt(){return appliedAt;} public void setAppliedAt(LocalDateTime value){this.appliedAt=value;}
  private LocalDateTime updatedAt;
 public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime value){this.updatedAt=value;}
 @Version private Long version;
 public Long getVersion(){return version;} public void setVersion(Long value){this.version=value;}
  private long lastRecruitmentEventSequence;
 public long getLastRecruitmentEventSequence(){return lastRecruitmentEventSequence;} public void setLastRecruitmentEventSequence(long value){this.lastRecruitmentEventSequence=value;}
@PrePersist void create(){appliedAt=updatedAt=LocalDateTime.now();} @PreUpdate void update(){updatedAt=LocalDateTime.now();}}
