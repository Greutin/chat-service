package com.dbakanov.chatapp.presence;

import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.AbstractSubProtocolEvent;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Objects;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PresenceEventListener {

    private final PresenceService presenceService;
    private final SimpMessagingTemplate messagingTemplate;

    @EventListener
    public void handleConnect(SessionConnectEvent event) {
        UUID userId = extractUserId(event);
        presenceService.setUserOnline(userId);
        messagingTemplate.convertAndSend("/topic/presence." + userId, "online");
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        UUID userId = extractUserId(event);
        presenceService.setUserOffline(userId);
        messagingTemplate.convertAndSend("/topic/presence." + userId, "offline");
    }

    private UUID extractUserId(AbstractSubProtocolEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String userIdStr = (String) Objects.requireNonNull(accessor.getSessionAttributes()).get("userId");
        return UUID.fromString(userIdStr);
    }
}
