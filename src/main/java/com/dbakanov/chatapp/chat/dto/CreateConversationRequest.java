package com.dbakanov.chatapp.chat.dto;

import java.util.List;
import java.util.UUID;

public record CreateConversationRequest(List<UUID> participantIds, String initialMessage) {
}
