package com.talentsync.gateway.filter;
import com.talentsync.gateway.security.JwtUtil;
import com.talentsync.gateway.exception.GatewayExceptionHandler;
import org.springframework.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.server.*;
import reactor.core.publisher.Mono;
import java.util.List;
public class JwtAuthenticationFilter implements WebFilter {
 private final JwtUtil jwt;
 public JwtAuthenticationFilter(JwtUtil jwt){this.jwt=jwt;}
 public static boolean isPublic(HttpMethod method,String path){return (HttpMethod.POST.equals(method)&&(path.equals("/api/auth/register")||path.equals("/api/auth/login")))||(HttpMethod.GET.equals(method)&&(path.equals("/api/jobs")||path.equals("/api/jobs/search")||path.matches("/api/jobs/[0-9]+")||path.equals("/actuator/health")));}
 public Mono<Void> filter(ServerWebExchange exchange,WebFilterChain chain){
  var request=exchange.getRequest().mutate().headers(h->h.keySet().removeIf(k->k.equalsIgnoreCase("X-Internal-Service-Token")||k.toLowerCase(java.util.Locale.ROOT).startsWith("x-user-")||k.equalsIgnoreCase("X-Role")||k.equalsIgnoreCase("X-Recruiter-Id")||k.equalsIgnoreCase("X-Candidate-Id"))).build();
  var e=exchange.mutate().request(request).build();
  String path=request.getPath().pathWithinApplication().value();
  if(path.startsWith("/internal")) return GatewayExceptionHandler.write(e,HttpStatus.FORBIDDEN,"Internal endpoint blocked");
  String header=request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
  if(header==null && (isPublic(request.getMethod(),path)||HttpMethod.OPTIONS.equals(request.getMethod())))return chain.filter(e);
  if(header==null||!header.startsWith("Bearer "))return GatewayExceptionHandler.write(e,HttpStatus.UNAUTHORIZED,"Bearer token required");
  UsernamePasswordAuthenticationToken auth;
  try {var c=jwt.validateToken(header.substring(7));auth=new UsernamePasswordAuthenticationToken(c.getSubject(),null,List.of(new SimpleGrantedAuthority("ROLE_"+c.get("role"))));}catch(RuntimeException ex){return GatewayExceptionHandler.write(e,HttpStatus.UNAUTHORIZED,"Invalid or expired token");}
  return chain.filter(e).contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth));
 }
}
