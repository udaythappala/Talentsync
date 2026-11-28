package com.talentsync.application.config;
import feign.RequestInterceptor; import org.springframework.context.annotation.*; import org.springframework.beans.factory.annotation.Value; import org.slf4j.MDC;
@Configuration public class FeignConfig { @Bean RequestInterceptor internalHeader(@Value("${internal.service.token}") String token){return t->{t.header("X-Internal-Service-Token",token);String id=MDC.get("correlationId");if(id!=null)t.header("X-Correlation-ID",id);};}}
