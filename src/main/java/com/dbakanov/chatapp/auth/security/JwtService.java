package com.dbakanov.chatapp.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Component
public class JwtService {

    private final Duration accessTtl;
    private final Duration refreshTtl;

    private final SecretKey signingKey;

    public JwtService(
            @Value("${jwt.secret}") String base64Secret,
            @Value("${jwt.access-token-ttl-seconds:900}") long accessSeconds,
            @Value("${jwt.refresh-token-ttl-seconds:604800}") long refreshSeconds
    ) {
        if (base64Secret == null || base64Secret.isBlank()) {
            throw new IllegalStateException("JWT secret is not configured (jwt.secret)");
        }

        this.accessTtl = Duration.ofSeconds(accessSeconds);
        this.refreshTtl = Duration.ofSeconds(refreshSeconds);

        byte[] keyBytes = Decoders.BASE64.decode(base64Secret);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(String username, UUID userId) {
        return buildToken(username, userId, accessTtl);
    }

    public String generateRefreshToken(String username, UUID userId) {
        return buildToken(username, userId, refreshTtl);
    }

    private String buildToken(String username, UUID userId, Duration ttl) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .claim("uid", userId.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(signingKey)
                .compact();
    }

    private Jws<Claims> parseClaimsJws(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token);
    }

    public Optional<String> extractUsername(String token) {
        try {
            Claims c = parseClaimsJws(token).getPayload();
            return Optional.ofNullable(c.getSubject());
        } catch (JwtException e) {
            return Optional.empty();
        }
    }

    public Optional<UUID> extractUserId(String token) {
        try {
            Claims c = parseClaimsJws(token).getPayload();
            Object uidObj = c.get("uid");
            if (uidObj == null) return Optional.empty();
            String uidStr = uidObj.toString();
            return Optional.of(UUID.fromString(uidStr));
        } catch (JwtException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    public UUID getUserIdOrThrow(String token) {
        return extractUserId(token).orElseThrow(() -> new IllegalArgumentException("Invalid token or uid missing"));
    }

    public boolean validateToken(String token) {
        try {
            parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public Instant getExpiration(String token) {
        Claims c = parseClaimsJws(token).getPayload();
        Date exp = c.getExpiration();
        return exp == null ? null : exp.toInstant();
    }
}
