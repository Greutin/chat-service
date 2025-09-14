package com.dbakanov.chatapp.chat.consumer;

import com.dbakanov.chatapp.chat.dto.SaveMessageResponse;
import com.dbakanov.chatapp.chat.events.ChatMessageEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketNotificationConsumer {

    private final SimpMessagingTemplate messagingTemplate;

    @KafkaListener(topics = {"chat-messages"}, groupId = "chat-websocket-notifier")
    public void consume(ConsumerRecord<String, ChatMessageEvent> record) {
        ChatMessageEvent event = record.value();

        log.info("Sending message {} to WebSocket clients", event.messageId());

        SaveMessageResponse messageResponse = new SaveMessageResponse(
                event.senderId(),
                event.content(),
                event.createdAt()
        );

        messagingTemplate.convertAndSend("/topic/conversations." + event.conversationId(), messageResponse);
    }

}
