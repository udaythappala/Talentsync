package com.talentsync.application.security;
import jakarta.servlet.http.*; import java.io.IOException; import com.fasterxml.jackson.databind.ObjectMapper; import com.talentsync.application.exception.ApiError;
public class JwtAuthenticationEntryPoint implements org.springframework.security.web.AuthenticationEntryPoint { public void commence(HttpServletRequest req,HttpServletResponse res,org.springframework.security.core.AuthenticationException ex)throws IOException{res.setStatus(401);res.setContentType("application/json");new ObjectMapper().writeValue(res.getOutputStream(),ApiError.of(401,"Authentication required or invalid token",req));} }

