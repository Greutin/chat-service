package com.dbakanov.chatapp.chat.dto;

import java.time.Instant;
import java.util.UUID;

public record CreateConversationResponse(
        UUID chatId,
        UUID userId1,
        UUID userId2,
        Instant createdAt) {
}
