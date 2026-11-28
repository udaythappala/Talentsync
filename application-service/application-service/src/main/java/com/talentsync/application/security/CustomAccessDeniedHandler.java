package com.talentsync.application.security;
import jakarta.servlet.http.*; import java.io.IOException; import com.fasterxml.jackson.databind.ObjectMapper; import com.talentsync.application.exception.ApiError;
public class CustomAccessDeniedHandler implements org.springframework.security.web.access.AccessDeniedHandler { public void handle(HttpServletRequest req,HttpServletResponse res,org.springframework.security.access.AccessDeniedException ex)throws IOException{res.setStatus(403);res.setContentType("application/json");new ObjectMapper().writeValue(res.getOutputStream(),ApiError.of(403,"Access denied",req));} }

