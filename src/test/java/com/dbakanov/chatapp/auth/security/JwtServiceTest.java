package com.dbakanov.chatapp.auth.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    private static final String SECRET = Base64.getEncoder().encodeToString("01234567890123456789012345678901".getBytes());

    JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, 3600, 86400);
    }

    @Test
    void generateAndParseToken_shouldReturnUsernameAndUserId() {
        UUID userId = UUID.randomUUID();
        String username = "user";
        String token = jwtService.generateAccessToken(username, userId);

        assertTrue(jwtService.validateToken(token));

        Optional<String> usernameFromToken = jwtService.extractUsername(token);
        Optional<UUID> userIdFromToken = jwtService.extractUserId(token);

        assertThat(usernameFromToken).hasValue(username);
        assertThat(userIdFromToken).hasValue(userId);
    }
}