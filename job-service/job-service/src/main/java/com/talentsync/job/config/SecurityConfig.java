package com.talentsync.job.config;

import com.talentsync.job.security.*;

import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtUtil jwt,
            @Value("${internal.service.token}") String token)
            throws Exception {

        return http
                .csrf(c -> c.disable())

                .sessionManagement(s -> s.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))

                .exceptionHandling(e -> e
                        .authenticationEntryPoint(
                                new JwtAuthenticationEntryPoint())
                        .accessDeniedHandler(
                                new CustomAccessDeniedHandler()))

                .authorizeHttpRequests(a -> a

                        .requestMatchers("/internal/**")
                        .hasRole("INTERNAL")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/jobs",
                                "/api/jobs/search")
                        .permitAll()

                        .requestMatchers(
                                new RegexRequestMatcher(
                                        "/api/jobs/[0-9]+", "GET"))
                        .permitAll()

                        .requestMatchers(
                                "/actuator/health",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html")
                        .permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/jobs/admin",
                                "/api/jobs/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers(
                                "/api/jobs/admin",
                                "/api/jobs/admin/**")
                        .denyAll()

                        .requestMatchers(
                                "/api/jobs/**",
                                "/api/jobs")
                        .hasRole("RECRUITER")

                        .anyRequest()
                        .denyAll())

                .addFilterBefore(
                        new JwtAuthenticationFilter(jwt),
                        UsernamePasswordAuthenticationFilter.class)

                .addFilterBefore(
                        new InternalAuthenticationFilter(token),
                        JwtAuthenticationFilter.class)

                .build();
    }
}