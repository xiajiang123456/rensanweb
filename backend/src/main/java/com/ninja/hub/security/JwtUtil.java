package com.ninja.hub.security;

import com.ninja.hub.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-hours:24}")
    private long expirationHours;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(User user) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + expirationHours * 60 * 60 * 1000);
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("nickname", user.getNickname() == null ? "" : user.getNickname())
                .claim("role", user.getRole())
                .issuedAt(now)
                .expiration(expire)
                .signWith(key())
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long remainingSeconds(String token) {
        try {
            Date exp = parseClaims(token).getExpiration();
            long seconds = (exp.getTime() - System.currentTimeMillis()) / 1000;
            return Math.max(seconds, 0);
        } catch (Exception e) {
            return 0;
        }
    }
}
