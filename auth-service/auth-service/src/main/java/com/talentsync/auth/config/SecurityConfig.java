package com.talentsync.auth.config;

import com.talentsync.auth.security.*;
import com.talentsync.auth.service.CustomUserDetailsService;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationProvider authenticationProvider(
            CustomUserDetailsService users,
            PasswordEncoder encoder) {

        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return provider;
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationProvider provider) {

        return new ProviderManager(provider);
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http, JwtUtil jwt) throws Exception {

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

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()

                        .requestMatchers(
                                "/actuator/health",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        .requestMatchers(
                                "/api/auth/admin/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/api/auth/me"
                        ).authenticated()

                        .anyRequest().denyAll()
                )

                .addFilterBefore(
                        new JwtAuthenticationFilter(jwt),
                        UsernamePasswordAuthenticationFilter.class
                )

                .build();
    }
}