package com.talentsync.recruitment;
import org.springframework.boot.autoconfigure.SpringBootApplication; import org.springframework.boot.SpringApplication; import org.springframework.cloud.openfeign.EnableFeignClients; import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication @EnableFeignClients @EnableScheduling public class RecruitmentServiceApplication {public static void main(String[] args){SpringApplication.run(RecruitmentServiceApplication.class,args);}}
