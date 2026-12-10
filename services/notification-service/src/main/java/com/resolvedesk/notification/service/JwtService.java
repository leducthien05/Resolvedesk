package com.resolvedesk.notification.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final String jwtSecret;

    public JwtService(
            @Value("${security.jwt.secret}") String jwtSecret
    ) {
        this.jwtSecret = jwtSecret;
    }

    public Claims parseAccessToken(String token) {
        // Kiểm tra chữ ký và hạn dùng trước khi đọc payload JWT.
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public UUID getUserId(String token) {
        // subject của JWT hiện tại là UUID của user.
        return UUID.fromString(parseAccessToken(token).getSubject());
    }

    public List<String> getRoles(String token) {
        return parseAccessToken(token).get("roles", List.class);
    }

    public List<String> getPermissions(String token) {
        return parseAccessToken(token).get("permissions", List.class);
    }

    private SecretKey getSigningKey() {
        // JWT_SECRET được lưu dạng Base64 trong .env.
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);

        if (keyBytes.length < 32) {
            throw new IllegalArgumentException(
                    "JWT secret must be at least 32 bytes"
            );
        }

        return Keys.hmacShaKeyFor(keyBytes);
    }
}