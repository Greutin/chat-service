package com.dbakanov.chatapp.presence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PresenceEventListenerTest {

    @Mock
    private PresenceService presenceService;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private PresenceEventListener presenceEventListener;

    @Test
    void handleConnect_shouldSetUserOnlineAndSendNotification() {
        UUID userId = UUID.randomUUID();
        SessionConnectEvent event = createConnectEvent(userId);

        presenceEventListener.handleConnect(event);

        verify(presenceService).setUserOnline(userId);
        verify(messagingTemplate).convertAndSend(eq("/topic/presence." + userId), eq("online"));
    }

    @Test
    void handleDisconnect_shouldSetUserOfflineAndSendNotification() {
        UUID userId = UUID.randomUUID();
        SessionDisconnectEvent event = createDisconnectEvent(userId);

        presenceEventListener.handleDisconnect(event);

        verify(presenceService).setUserOffline(userId);
        verify(messagingTemplate).convertAndSend(eq("/topic/presence." + userId), eq("offline"));
    }

    private SessionConnectEvent createConnectEvent(UUID userId) {
        Map<String, Object> sessionAttributes = new HashMap<>();
        sessionAttributes.put("userId", userId.toString());

        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.CONNECT);
        accessor.setSessionAttributes(sessionAttributes);

        Message<byte[]> message = org.springframework.messaging.support.MessageBuilder
                .withPayload(new byte[0])
                .setHeaders(accessor)
                .build();

        return new SessionConnectEvent(this, message);
    }

    private SessionDisconnectEvent createDisconnectEvent(UUID userId) {
        Map<String, Object> sessionAttributes = new HashMap<>();
        sessionAttributes.put("userId", userId.toString());

        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.DISCONNECT);
        accessor.setSessionAttributes(sessionAttributes);

        Message<byte[]> message = org.springframework.messaging.support.MessageBuilder
                .withPayload(new byte[0])
                .setHeaders(accessor)
                .build();

        return new SessionDisconnectEvent(this, message, "test", CloseStatus.NORMAL);
    }
}