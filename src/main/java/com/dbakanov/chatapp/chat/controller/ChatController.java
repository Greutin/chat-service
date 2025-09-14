package com.dbakanov.chatapp.chat.controller;

import com.dbakanov.chatapp.chat.dto.SaveMessageRequest;
import com.dbakanov.chatapp.chat.dto.TypingEvent;
import com.dbakanov.chatapp.chat.producer.ChatMessageProducer;
import com.dbakanov.chatapp.presence.PresenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final PresenceService presenceService;
    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMessageProducer chatMessageProducer;

    @MessageMapping("/chat/{convId}")
    public void sendMessage(@DestinationVariable UUID convId, @Payload SaveMessageRequest req, Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        chatMessageProducer.sendMessage(req, convId, userId);
        presenceService.refreshOnline(userId);
    }

    @MessageMapping("/typing/{convId}")
    public void typing(@DestinationVariable UUID convId, @Payload TypingEvent event, Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        presenceService.refreshOnline(userId);
        presenceService.setTyping(convId, userId);
        messagingTemplate.convertAndSend("/topic/typing." + convId, event);
    }

    @MessageMapping("/ping")
    public void ping(Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        presenceService.refreshOnline(userId);
    }
}
