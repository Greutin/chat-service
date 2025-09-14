package com.dbakanov.chatapp.chat.consumer;

import com.dbakanov.chatapp.chat.dto.SaveMessageResponse;
import com.dbakanov.chatapp.chat.events.ChatMessageEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class WebSocketNotificationConsumerTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private WebSocketNotificationConsumer webSocketNotificationConsumer;

    @Test
    void consume_ValidChatMessageEvent_SendsToWebSocket() {
        Instant now = Instant.now();
        UUID messageId = UUID.randomUUID();
        UUID conversationId = UUID.randomUUID();
        UUID senderId = UUID.randomUUID();
        ChatMessageEvent event = new ChatMessageEvent(
                messageId,
                conversationId,
                senderId,
                "Hello World!",
                now
        );

        ConsumerRecord<String, ChatMessageEvent> record =
                new ConsumerRecord<>("chat-messages", 0, 0, "key", event);

        webSocketNotificationConsumer.consume(record);

        ArgumentCaptor<SaveMessageResponse> responseCaptor =
                ArgumentCaptor.forClass(SaveMessageResponse.class);
        ArgumentCaptor<String> destinationCaptor =
                ArgumentCaptor.forClass(String.class);

        verify(messagingTemplate).convertAndSend(
                destinationCaptor.capture(),
                responseCaptor.capture()
        );

        SaveMessageResponse sentResponse = responseCaptor.getValue();
        String destination = destinationCaptor.getValue();

        assertEquals("/topic/conversations." + conversationId, destination);
        assertEquals(senderId, sentResponse.senderId());
        assertEquals("Hello World!", sentResponse.content());
        assertEquals(now, sentResponse.createdAt());
    }

    @Test
    void consume_MultipleEvents_SendsToCorrectDestinations() {
        Instant now = Instant.now();
        UUID messageId = UUID.randomUUID();
        UUID conversationId = UUID.randomUUID();
        UUID senderId = UUID.randomUUID();
        ChatMessageEvent event1 = new ChatMessageEvent(
                messageId,
                conversationId,
                senderId,
                "Message 1",
                now
        );
        UUID messageId2 = UUID.randomUUID();
        UUID conversationId2 = UUID.randomUUID();
        UUID senderId2 = UUID.randomUUID();
        ChatMessageEvent event2 = new ChatMessageEvent(
                messageId2,
                conversationId2,
                senderId2,
                "Message 2",
                now
        );

        ConsumerRecord<String, ChatMessageEvent> record1 =
                new ConsumerRecord<>("chat-messages", 0, 0, "key", event1);
        ConsumerRecord<String, ChatMessageEvent> record2 =
                new ConsumerRecord<>("chat-messages", 0, 0, "key", event2);

        webSocketNotificationConsumer.consume(record1);
        webSocketNotificationConsumer.consume(record2);

        verify(messagingTemplate).convertAndSend(
                "/topic/conversations." + conversationId,
                new SaveMessageResponse(senderId, "Message 1", now));
        verify(messagingTemplate).convertAndSend(
                "/topic/conversations." + conversationId2,
                new SaveMessageResponse(senderId2, "Message 2", now));
    }

    @Test
    void consume_EventWithNullValues_HandlesGracefully() {
        Instant now = Instant.now();
        ChatMessageEvent event1 = new ChatMessageEvent(
                null,
                null,
                null,
                null,
                now
        );

        ConsumerRecord<String, ChatMessageEvent> record =
                new ConsumerRecord<>("chat-messages", 0, 0, "key", event1);

        webSocketNotificationConsumer.consume(record);

        ArgumentCaptor<SaveMessageResponse> responseCaptor = ArgumentCaptor.forClass(SaveMessageResponse.class);
        ArgumentCaptor<String> destinationCaptor = ArgumentCaptor.forClass(String.class);

        verify(messagingTemplate).convertAndSend(
                destinationCaptor.capture(),
                responseCaptor.capture()
        );

        SaveMessageResponse sentResponse = responseCaptor.getValue();
        String destination = destinationCaptor.getValue();

        assertEquals("/topic/conversations.null", destination);
        assertNull(sentResponse.senderId());
        assertNull(sentResponse.content());
        assertEquals(now, sentResponse.createdAt());
    }
}