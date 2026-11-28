package com.talentsync.application.entity;
import jakarta.persistence.*; import java.time.*; import com.talentsync.application.enums.*;
@Entity @Table(name="application_outbox",indexes=@Index(columnList="status,next_attempt_at")) public class ApplicationOutboxEvent {
 public ApplicationOutboxEvent(){}
 @Id private String eventId;
 public String getEventId(){return eventId;} public void setEventId(String value){this.eventId=value;}
 @Column(nullable=false) private Long applicationId;
 public Long getApplicationId(){return applicationId;} public void setApplicationId(Long value){this.applicationId=value;}
  private String eventType;
 public String getEventType(){return eventType;} public void setEventType(String value){this.eventType=value;}
  private String payload;
 public String getPayload(){return payload;} public void setPayload(String value){this.payload=value;}
 @Enumerated(EnumType.STRING) private OutboxStatus status;
 public OutboxStatus getStatus(){return status;} public void setStatus(OutboxStatus value){this.status=value;}
  private int retryCount;
 public int getRetryCount(){return retryCount;} public void setRetryCount(int value){this.retryCount=value;}
  private LocalDateTime nextAttemptAt;
 public LocalDateTime getNextAttemptAt(){return nextAttemptAt;} public void setNextAttemptAt(LocalDateTime value){this.nextAttemptAt=value;}
  private LocalDateTime createdAt;
 public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime value){this.createdAt=value;}
  private String lastError;
 public String getLastError(){return lastError;} public void setLastError(String value){this.lastError=value;}
 @Version private Long version;
 public Long getVersion(){return version;} public void setVersion(Long value){this.version=value;}
}
