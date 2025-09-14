package com.dbakanov.chatapp.chat.producer;

import com.dbakanov.chatapp.chat.dto.SaveMessageRequest;
import com.dbakanov.chatapp.chat.events.ChatMessageEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatMessageProducerTest {

    @Mock
    private KafkaTemplate<String, ChatMessageEvent> kafkaTemplate;

    @InjectMocks
    private ChatMessageProducer chatMessageProducer;

    @Test
    void sendMessage_shouldSendEventToKafka_withGeneratedId() {
        UUID conversationId = UUID.randomUUID();
        UUID senderId = UUID.randomUUID();
        SaveMessageRequest request = new SaveMessageRequest("Hello!", Instant.now());

        chatMessageProducer.sendMessage(request, conversationId, senderId);

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<ChatMessageEvent> eventCaptor = ArgumentCaptor.forClass(ChatMessageEvent.class);

        verify(kafkaTemplate, times(1)).send(eq("chat-messages"), keyCaptor.capture(), eventCaptor.capture());

        ChatMessageEvent event = eventCaptor.getValue();

        assertThat(event.messageId()).isNotNull();
        assertThat(event.conversationId()).isEqualTo(conversationId);
        assertThat(event.senderId()).isEqualTo(senderId);
        assertThat(event.content()).isEqualTo("Hello!");
        assertThat(event.createdAt()).isNotNull();

        assertThat(keyCaptor.getValue()).isEqualTo(event.messageId().toString());
    }

    @Test
    void sendMessage_shouldUseNowIfCreatedAtIsNull() {
        UUID conversationId = UUID.randomUUID();
        UUID senderId = UUID.randomUUID();
        SaveMessageRequest request = new SaveMessageRequest("No timestamp", null);

        Instant beforeMessage = Instant.now();

        chatMessageProducer.sendMessage(request, conversationId, senderId);

        ArgumentCaptor<ChatMessageEvent> eventCaptor = ArgumentCaptor.forClass(ChatMessageEvent.class);

        verify(kafkaTemplate, times(1)).send(eq("chat-messages"), anyString(), eventCaptor.capture());

        ChatMessageEvent event = eventCaptor.getValue();
        assertThat(event.createdAt()).isNotNull();
        assertThat(event.createdAt()).isBetween(beforeMessage, Instant.now());
    }

}