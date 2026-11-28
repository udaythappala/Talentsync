package com.talentsync.recruitment.security;
import jakarta.servlet.*; import jakarta.servlet.http.*; import java.io.IOException; import java.util.List;
import org.springframework.web.filter.OncePerRequestFilter; import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; import org.springframework.security.core.authority.SimpleGrantedAuthority;
public class JwtAuthenticationFilter extends OncePerRequestFilter {
 private final JwtUtil jwt; public JwtAuthenticationFilter(JwtUtil jwt){this.jwt=jwt;}
 protected boolean shouldNotFilter(HttpServletRequest r){return r.getServletPath().startsWith("/internal/");}
 protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
 String h=req.getHeader("Authorization"); if(h!=null){try{if(!h.startsWith("Bearer "))throw new IllegalArgumentException(); var c=jwt.validateToken(h.substring(7)); var p=new AuthenticatedUser(((Number)c.get("userId")).longValue(),c.getSubject(),c.get("role",String.class)); SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(p,null,List.of(new SimpleGrantedAuthority("ROLE_"+p.role()))));}catch(io.jsonwebtoken.JwtException|IllegalArgumentException e){SecurityContextHolder.clearContext(); new JwtAuthenticationEntryPoint().commence(req,res,null);return;}} chain.doFilter(req,res);
 }}

