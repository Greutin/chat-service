package com.dbakanov.chatapp.chat.consumer;

import com.dbakanov.chatapp.chat.entity.Conversation;
import com.dbakanov.chatapp.chat.entity.Message;
import com.dbakanov.chatapp.chat.events.ChatMessageEvent;
import com.dbakanov.chatapp.chat.repository.ConversationRepository;
import com.dbakanov.chatapp.chat.repository.MessageRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class MessagePersistenceConsumerTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private ConversationRepository conversationRepository;

    @InjectMocks
    private MessagePersistenceConsumer messagePersistenceConsumer;

    @Test
    void consume_shouldSaveMessageWhenDataIsValid() {
        UUID messageId = UUID.randomUUID();
        UUID conversationId = UUID.randomUUID();
        UUID senderId = UUID.randomUUID();
        ChatMessageEvent event = new ChatMessageEvent(
                messageId,
                conversationId,
                senderId,
                "Hello!",
                Instant.now()
        );
        Conversation conversation = Conversation.builder()
                .id(conversationId)
                .createdAt(Instant.now())
                .user1Id(senderId)
                .user2Id(UUID.randomUUID())
                .updatedAt(Instant.now())
                .build();

        when(messageRepository.existsById(messageId)).thenReturn(false);
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.of(conversation));

        messagePersistenceConsumer.consume(new ConsumerRecord<>("chat-messages", 1, 0, messageId.toString(), event));

        ArgumentCaptor<Message> messageCapture = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).existsById(eq(messageId));
        verify(conversationRepository).findById(eq(conversationId));
        verify(messageRepository).save(messageCapture.capture());

        Message savedMessage = messageCapture.getValue();
        assertEquals(savedMessage.getId(), messageId);
        assertEquals(savedMessage.getConversation(), conversation);
        assertEquals(savedMessage.getContent(), event.content());
        assertEquals(savedMessage.getCreatedAt(), event.createdAt());
    }

    @Test
    void consume_shouldNotSaveMessage_WhenMessageAlreadyExists(CapturedOutput output) {
        UUID messageId = UUID.randomUUID();
        UUID conversationId = UUID.randomUUID();
        UUID senderId = UUID.randomUUID();
        ChatMessageEvent event = new ChatMessageEvent(
                messageId,
                conversationId,
                senderId,
                "Hello!",
                Instant.now()
        );

        when(messageRepository.existsById(messageId)).thenReturn(true);

        messagePersistenceConsumer.consume(new ConsumerRecord<>("chat-messages", 1, 0, messageId.toString(), event));

        verify(messageRepository).existsById(eq(messageId));
        verify(conversationRepository, never()).findById(any());
        verify(messageRepository, never()).save(any());

        assertThat(output).contains("already exists, skipped");
    }

    @Test
    void consume_shouldNotSaveMessage_WhenConversationNotExists(CapturedOutput output) {
        UUID messageId = UUID.randomUUID();
        UUID conversationId = UUID.randomUUID();
        UUID senderId = UUID.randomUUID();
        ChatMessageEvent event = new ChatMessageEvent(
                messageId,
                conversationId,
                senderId,
                "Hello!",
                Instant.now()
        );

        when(messageRepository.existsById(messageId)).thenReturn(false);
        when(conversationRepository.findById(conversationId)).thenReturn(Optional.empty());

        messagePersistenceConsumer.consume(new ConsumerRecord<>("chat-messages", 1, 0, messageId.toString(), event));

        verify(messageRepository).existsById(eq(messageId));
        verify(conversationRepository).findById(eq(conversationId));
        verify(messageRepository, never()).save(any());

        assertThat(output).contains("not found for message");
    }
}