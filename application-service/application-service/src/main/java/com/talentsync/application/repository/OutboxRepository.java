package com.talentsync.application.repository;
import com.talentsync.application.entity.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import java.time.*; import java.util.*;
public interface OutboxRepository extends JpaRepository<ApplicationOutboxEvent,String>{ @Query(value="select * from application_outbox where status in ('PENDING','PROCESSING') and next_attempt_at <= :now order by created_at limit 1 for update skip locked",nativeQuery=true) Optional<ApplicationOutboxEvent> claim(@Param("now") LocalDateTime now); }
