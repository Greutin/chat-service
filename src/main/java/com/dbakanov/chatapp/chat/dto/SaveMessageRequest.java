package com.dbakanov.chatapp.chat.dto;

import java.time.Instant;

public record SaveMessageRequest(
        String content,
        Instant createdAt
) {
}
