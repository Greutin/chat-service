package com.dbakanov.chatapp.chat.controller;

import com.dbakanov.chatapp.chat.dto.SaveMessageRequest;
import com.dbakanov.chatapp.chat.dto.SaveMessageResponse;
import com.dbakanov.chatapp.chat.dto.TypingEvent;
import com.dbakanov.chatapp.chat.producer.ChatMessageProducer;
import com.dbakanov.chatapp.config.StompPrincipal;
import com.dbakanov.chatapp.presence.PresenceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.security.Principal;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

    @Mock
    private PresenceService presenceService;

    @Mock
    private SimpMessagingTemplate simpMessagingTemplate;

    @Mock
    private ChatMessageProducer chatMessageProducer;

    @InjectMocks
    private ChatController chatController;

    @Test
    void sendMessage_callsServicesAndSends() {
        UUID convId = UUID.randomUUID();
        UUID senderId = UUID.randomUUID();
        Principal principal = new StompPrincipal(senderId.toString());
        SaveMessageRequest req = new SaveMessageRequest("test message", Instant.now());
        SaveMessageResponse resp = new SaveMessageResponse(senderId, req.content(), Instant.now());

        chatController.sendMessage(convId, req, principal);

        verify(chatMessageProducer).sendMessage(req, convId, senderId);
        verify(presenceService).refreshOnline(senderId);
    }

    @Test
    void typing_callsServices() {
        UUID convId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Principal principal = new StompPrincipal(userId.toString());
        TypingEvent req = new TypingEvent(true);

        chatController.typing(convId, req, principal);

        verify(presenceService).refreshOnline(userId);
        verify(presenceService).setTyping(convId, userId);
        verify(simpMessagingTemplate).convertAndSend("/topic/typing." + convId, req);
    }

    @Test
    void ping_callsServices() {
        UUID userId = UUID.randomUUID();
        Principal principal = new StompPrincipal(userId.toString());

        chatController.ping(principal);

        verify(presenceService).refreshOnline(userId);
    }
}