package com.dbakanov.chatapp.chat.producer;

import com.dbakanov.chatapp.chat.dto.SaveMessageRequest;
import com.dbakanov.chatapp.chat.events.ChatMessageEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ChatMessageProducer {
    private final KafkaTemplate<String, ChatMessageEvent> kafkaTemplate;

    public void sendMessage(SaveMessageRequest request, UUID conversationId, UUID senderId) {
        UUID messageId = UUID.randomUUID();
        ChatMessageEvent event = new ChatMessageEvent(
                messageId,
                conversationId,
                senderId,
                request.content(),
                request.createdAt() != null ? request.createdAt() : Instant.now()
        );

        kafkaTemplate.send("chat-messages", messageId.toString(), event);
        log.info("Produced message {} to Kafka", event.messageId().toString());
    }
}
