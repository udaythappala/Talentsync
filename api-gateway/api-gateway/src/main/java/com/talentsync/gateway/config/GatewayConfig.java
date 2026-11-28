package com.talentsync.gateway.config;
import org.springframework.context.annotation.*;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
@Configuration
public class GatewayConfig {
 @Bean RouteLocator routes(RouteLocatorBuilder b){return b.routes()
 .route("auth",r->r.path("/api/auth/**").uri("lb://auth-service"))
 .route("jobs",r->r.path("/api/jobs","/api/jobs/**").uri("lb://job-service"))
 .route("applications",r->r.path("/api/applications","/api/applications/**").uri("lb://application-service"))
 .route("recruitment",r->r.path("/api/recruitment","/api/recruitment/**").uri("lb://recruitment-service")).build();}
}
