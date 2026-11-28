package com.talentsync.application.exception;
public record ApiError(String timestamp,int status,String error,String message,String path,String correlationId) { public static ApiError of(int status,String message,jakarta.servlet.http.HttpServletRequest req){return new ApiError(java.time.Instant.now().toString(),status,org.springframework.http.HttpStatus.valueOf(status).getReasonPhrase(),message,req.getRequestURI(),req.getHeader("X-Correlation-Id"));} }

