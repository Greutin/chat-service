package com.dbakanov.chatapp.chat.dto;

import java.time.Instant;
import java.util.UUID;

public record ChatMessageDTO(
        UUID id,
        UUID senderId,
        String content,
        Instant createdAt
) {
}
