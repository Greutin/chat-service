package com.dbakanov.chatapp.chat.dto;

import java.time.Instant;
import java.util.UUID;

public record SaveMessageResponse(
        UUID senderId,
        String content,
        Instant createdAt
) {
}
