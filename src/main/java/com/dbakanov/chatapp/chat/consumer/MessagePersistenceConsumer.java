package com.dbakanov.chatapp.chat.consumer;

import com.dbakanov.chatapp.chat.entity.Conversation;
import com.dbakanov.chatapp.chat.entity.Message;
import com.dbakanov.chatapp.chat.events.ChatMessageEvent;
import com.dbakanov.chatapp.chat.repository.ConversationRepository;
import com.dbakanov.chatapp.chat.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class MessagePersistenceConsumer {
    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;

    @KafkaListener(topics = {"chat-messages"}, groupId = "chat-db-writer")
    public void consume(ConsumerRecord<String, ChatMessageEvent> record) {
        ChatMessageEvent event = record.value();
        log.info("Persisting message {}", event.messageId());

        if (messageRepository.existsById(event.messageId())) {
            log.info("Message {} already exists, skipped", event.messageId());
            return;
        }

        Optional<Conversation> conversation = conversationRepository.findById(event.conversationId());

        if (conversation.isEmpty()) {
            log.warn("Conversation by id {} not found for message {}, skipped", event.conversationId(), event.messageId());
            return;
        }

        Message message = Message.builder()
                .id(event.messageId())
                .senderId(event.senderId())
                .content(event.content())
                .conversation(conversation.get())
                .createdAt(event.createdAt())
                .build();
        messageRepository.save(message);
    }
}
