package com.talentsync.gateway;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import com.talentsync.gateway.filter.JwtAuthenticationFilter;
import static org.junit.jupiter.api.Assertions.*;
class JwtAuthenticationFilterTest {
 @Test void publicRoutes(){assertTrue(JwtAuthenticationFilter.isPublic(HttpMethod.GET,"/api/jobs/12"));assertTrue(JwtAuthenticationFilter.isPublic(HttpMethod.POST,"/api/auth/login"));assertFalse(JwtAuthenticationFilter.isPublic(HttpMethod.GET,"/api/jobs/my-jobs"));assertFalse(JwtAuthenticationFilter.isPublic(HttpMethod.POST,"/api/jobs"));}
}
