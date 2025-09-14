package com.dbakanov.chatapp.chat.events;

import java.time.Instant;
import java.util.UUID;

public record ChatMessageEvent(
        UUID messageId,
        UUID conversationId,
        UUID senderId,
        String content,
        Instant createdAt
) {
}
