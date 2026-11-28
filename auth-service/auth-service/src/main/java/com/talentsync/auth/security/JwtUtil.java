package com.talentsync.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private final JwtParser parser;
    private final SecretKey key;
    private final String issuer, audience;
    private final long expiration;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.issuer}") String issuer,
            @Value("${jwt.audience}") String audience,
            @Value("${jwt.expiration}") long expiration) {

        this.issuer = issuer;
        this.audience = audience;
        this.expiration = expiration;

        byte[] bytes = Decoders.BASE64.decode(secret);

        if (bytes.length < 32) {
            throw new IllegalArgumentException(
                    "JWT_SECRET must contain at least 32 random bytes encoded in Base64");
        }

        key = new javax.crypto.spec.SecretKeySpec(
                bytes, "HmacSHA256");

        parser = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .requireAudience(audience)
                .build();
    }

    public String generateToken(
            com.talentsync.auth.entity.User user) {

        long now = System.currentTimeMillis();

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getUserId())
                .claim("role", user.getRole().name())
                .issuer(issuer)
                .audience()
                .add(audience)
                .and()
                .issuedAt(new java.util.Date(now))
                .expiration(new java.util.Date(now + expiration))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public long expiresIn() {
        return expiration / 1000;
    }

    public String extractEmail(String token) {
        return validateToken(token).getSubject();
    }

    public long extractUserId(String token) {
        return ((Number) validateToken(token)
                .get("userId")).longValue();
    }

    public String extractRole(String token) {
        return validateToken(token)
                .get("role", String.class);
    }

    public java.util.Date extractExpiration(String token) {
        return validateToken(token).getExpiration();
    }

    public Claims validateToken(String token) {

        Jws<Claims> signed = parser.parseSignedClaims(token);

        Claims c = signed.getPayload();

        if (!"HS256".equals(signed.getHeader().getAlgorithm())
                || c.getExpiration() == null
                || c.getIssuedAt() == null
                || c.getSubject() == null
                || c.getSubject().isBlank()
                || !(c.get("userId") instanceof Number n)
                || n.longValue() <= 0
                || !(
                    "RECRUITER".equals(c.get("role"))
                    || "CANDIDATE".equals(c.get("role"))
                    || "ADMIN".equals(c.get("role"))
                )) {

            throw new JwtException("Invalid claims");
        }

        return c;
    }
}