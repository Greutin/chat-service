package com.dbakanov.chatapp.chat.dto;

import java.time.Instant;
import java.util.UUID;

public record ConversationDTO(UUID id, String title, Instant createdAt) {
}
