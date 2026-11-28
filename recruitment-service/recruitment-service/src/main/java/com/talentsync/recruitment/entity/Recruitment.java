package com.talentsync.recruitment.entity;
import jakarta.persistence.*; import java.time.*; import com.talentsync.recruitment.enums.*;
@Entity @Table(name="recruitment",indexes={@Index(columnList="candidate_id"),@Index(columnList="recruiter_id")}) public class Recruitment {
 public Recruitment(){}
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long recruitmentId;
 public Long getRecruitmentId(){return recruitmentId;} public void setRecruitmentId(Long value){this.recruitmentId=value;}
 @Column(nullable=false,unique=true) private Long applicationId;
 public Long getApplicationId(){return applicationId;} public void setApplicationId(Long value){this.applicationId=value;}
 @Column(nullable=false) private Long candidateId;
 public Long getCandidateId(){return candidateId;} public void setCandidateId(Long value){this.candidateId=value;}
 @Column(nullable=false) private Long recruiterId;
 public Long getRecruiterId(){return recruiterId;} public void setRecruiterId(Long value){this.recruiterId=value;}
  private OffsetDateTime interviewDate;
 public OffsetDateTime getInterviewDate(){return interviewDate;} public void setInterviewDate(OffsetDateTime value){this.interviewDate=value;}
 @Enumerated(EnumType.STRING) private InterviewMode interviewMode;
 public InterviewMode getInterviewMode(){return interviewMode;} public void setInterviewMode(InterviewMode value){this.interviewMode=value;}
 @Column(length=2048) private String interviewLink;
 public String getInterviewLink(){return interviewLink;} public void setInterviewLink(String value){this.interviewLink=value;}
  private String interviewLocation;
 public String getInterviewLocation(){return interviewLocation;} public void setInterviewLocation(String value){this.interviewLocation=value;}
  private String interviewerName;
 public String getInterviewerName(){return interviewerName;} public void setInterviewerName(String value){this.interviewerName=value;}
 @Enumerated(EnumType.STRING) @Column(nullable=false) private InterviewStatus interviewStatus;
 public InterviewStatus getInterviewStatus(){return interviewStatus;} public void setInterviewStatus(InterviewStatus value){this.interviewStatus=value;}
 @Column(length=4000) private String feedback;
 public String getFeedback(){return feedback;} public void setFeedback(String value){this.feedback=value;}
 @Enumerated(EnumType.STRING) @Column(nullable=false) private FinalStatus finalStatus;
 public FinalStatus getFinalStatus(){return finalStatus;} public void setFinalStatus(FinalStatus value){this.finalStatus=value;}
 @Column(nullable=false) private LocalDateTime createdAt;
 public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime value){this.createdAt=value;}
 @Column(nullable=false) private LocalDateTime updatedAt;
 public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime value){this.updatedAt=value;}
 @Version private Long version;
 public Long getVersion(){return version;} public void setVersion(Long value){this.version=value;}
  private long eventSequence;
 public long getEventSequence(){return eventSequence;} public void setEventSequence(long value){this.eventSequence=value;}
}
