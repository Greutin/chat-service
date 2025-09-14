package com.dbakanov.chatapp.presence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PresenceServiceTest {

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private PresenceService presenceService;

    private UUID testUserId;
    private UUID testConvId;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();
        testConvId = UUID.randomUUID();
    }

    @Test
    void setUserOnline_shouldSetKeyWithCorrectTTL() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        presenceService.setUserOnline(testUserId);

        verify(valueOperations).set(
                eq("presence:" + testUserId),
                eq("online"),
                eq(Duration.ofSeconds(60))
        );
    }

    @Test
    void setUserOffline_shouldSetKeyWithCorrectTTL() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        presenceService.setUserOffline(testUserId);

        verify(valueOperations).set(
                eq("presence:" + testUserId),
                eq("offline"),
                eq(Duration.ofSeconds(60))
        );
    }

    @Test
    void getUserStatus_shouldReturnStatus() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("presence:" + testUserId)).thenReturn("online");

        String status = presenceService.getUserStatus(testUserId);

        assertEquals("online", status);
        verify(valueOperations).get("presence:" + testUserId);
    }

    @Test
    void refreshOnline_keyExists_shouldExtendTTL() {
        when(stringRedisTemplate.hasKey("presence:" + testUserId)).thenReturn(true);

        presenceService.refreshOnline(testUserId);

        verify(stringRedisTemplate).expire("presence:" + testUserId, Duration.ofSeconds(60));
        verify(valueOperations, never()).set(any(), any(), any());
    }

    @Test
    void refreshOnline_keyNotExists_shouldSetOnline() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(stringRedisTemplate.hasKey("presence:" + testUserId)).thenReturn(false);

        presenceService.refreshOnline(testUserId);

        verify(stringRedisTemplate, never()).expire(any(), any());
        verify(valueOperations).set(
                eq("presence:" + testUserId),
                eq("online"),
                eq(Duration.ofSeconds(60))
        );
    }

    @Test
    void setTyping_shouldSetKeyWithShortTTL() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        presenceService.setTyping(testConvId, testUserId);

        verify(valueOperations).set(
                eq("typing:" + testConvId + ":" + testUserId),
                eq("true"),
                eq(Duration.ofSeconds(5))
        );
    }

    @Test
    void isTyping_shouldReturnTrueWhenTyping() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("typing:" + testConvId + ":" + testUserId)).thenReturn("true");

        boolean isTyping = presenceService.isTyping(testConvId, testUserId);

        assertTrue(isTyping);
    }

    @Test
    void isTyping_shouldReturnFalseWhenNotTyping() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("typing:" + testConvId + ":" + testUserId)).thenReturn(null);

        boolean isTyping = presenceService.isTyping(testConvId, testUserId);

        assertFalse(isTyping);
    }

    @Test
    void isTyping_shouldReturnFalseWhenOtherValue() {
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("typing:" + testConvId + ":" + testUserId)).thenReturn("false");

        boolean isTyping = presenceService.isTyping(testConvId, testUserId);

        assertFalse(isTyping);
    }
}