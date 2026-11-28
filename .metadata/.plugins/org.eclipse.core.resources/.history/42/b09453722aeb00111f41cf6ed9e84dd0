package com.talentsync.gateway.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private final JwtParser parser;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.issuer}") String issuer,
            @Value("${jwt.audience}") String audience) {

        byte[] bytes = Decoders.BASE64.decode(secret);

        if (bytes.length < 32) {
            throw new IllegalArgumentException(
                    "JWT_SECRET must contain at least 32 random bytes encoded in Base64");
        }

        SecretKey key = new javax.crypto.spec.SecretKeySpec(
                bytes, "HmacSHA256");

        parser = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .requireAudience(audience)
                .build();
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