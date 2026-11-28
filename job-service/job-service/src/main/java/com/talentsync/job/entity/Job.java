package com.talentsync.job.entity;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDateTime; import com.talentsync.job.enums.JobStatus;
@Entity @Table(name="jobs",indexes={@Index(name="idx_jobs_recruiter",columnList="recruiter_id"),@Index(name="idx_jobs_status",columnList="status")}) public class Job { public Job(){}
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long jobId; public Long getJobId(){return jobId;} public void setJobId(Long value){this.jobId=value;}
@Column(nullable=false) private Long recruiterId; public Long getRecruiterId(){return recruiterId;} public void setRecruiterId(Long value){this.recruiterId=value;}
@Column(nullable=false) private String companyName; public String getCompanyName(){return companyName;} public void setCompanyName(String value){this.companyName=value;}
@Column(nullable=false) private String role; public String getRole(){return role;} public void setRole(String value){this.role=value;}
@Column(nullable=false,length=10000) private String description; public String getDescription(){return description;} public void setDescription(String value){this.description=value;}
@Column(nullable=false) private String location; public String getLocation(){return location;} public void setLocation(String value){this.location=value;}
@Column(nullable=false,length=2000) private String requiredSkills; public String getRequiredSkills(){return requiredSkills;} public void setRequiredSkills(String value){this.requiredSkills=value;}
@Column(nullable=false) private String experience; public String getExperience(){return experience;} public void setExperience(String value){this.experience=value;}
@Column(precision=19,scale=2) private BigDecimal salary; public BigDecimal getSalary(){return salary;} public void setSalary(BigDecimal value){this.salary=value;}
@Column(nullable=false) private Integer vacancies; public Integer getVacancies(){return vacancies;} public void setVacancies(Integer value){this.vacancies=value;}
@Enumerated(EnumType.STRING) @Column(nullable=false) private JobStatus status; public JobStatus getStatus(){return status;} public void setStatus(JobStatus value){this.status=value;}
@Column(nullable=false) private LocalDateTime createdAt; public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime value){this.createdAt=value;}
@Column(nullable=false) private LocalDateTime updatedAt; public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime value){this.updatedAt=value;}
@Version private Long version; public Long getVersion(){return version;} public void setVersion(Long value){this.version=value;}
}
