package com.dbakanov.chatapp.chat.service;

import com.dbakanov.chatapp.chat.dto.ChatMessageDTO;
import com.dbakanov.chatapp.chat.dto.SaveMessageRequest;
import com.dbakanov.chatapp.chat.dto.SaveMessageResponse;
import com.dbakanov.chatapp.chat.entity.Conversation;
import com.dbakanov.chatapp.chat.entity.Message;
import com.dbakanov.chatapp.chat.entity.MessageStatus;
import com.dbakanov.chatapp.chat.entity.User;
import com.dbakanov.chatapp.chat.repository.ConversationRepository;
import com.dbakanov.chatapp.chat.repository.MessageRepository;
import com.dbakanov.chatapp.common.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MessageService messageService;

    @Test
    void saveMessage_success() {
        UUID conversationId = UUID.randomUUID();
        UUID senderId = UUID.randomUUID();
        UUID user2Id = UUID.randomUUID();
        SaveMessageRequest request = new SaveMessageRequest("Hello", Instant.now());

        Conversation conversation = new Conversation(senderId, user2Id);
        when(conversationRepository.findById(eq(conversationId))).thenReturn(Optional.of(conversation));

        SaveMessageResponse response = messageService.saveMessage(conversationId, request, senderId);

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).save(captor.capture());
        Message saved = captor.getValue();

        assertThat(saved.getConversation()).isEqualTo(conversation);
        assertThat(saved.getSenderId()).isEqualTo(senderId);
        assertThat(saved.getContent()).isEqualTo("Hello");
        assertThat(saved.getStatus()).isEqualTo(MessageStatus.SENT);

        assertThat(response.senderId()).isEqualTo(senderId);
        assertThat(response.content()).isEqualTo("Hello");
        assertThat(response.createdAt()).isNotNull();
    }

    @Test
    void saveMessage_conversationNotFound_throwsException() {
        UUID conversationId = UUID.randomUUID();

        SaveMessageRequest request = new SaveMessageRequest("Hello", null);

        when(conversationRepository.findById(eq(conversationId))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> messageService.saveMessage(conversationId, request, UUID.randomUUID()))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("conversation not found");
    }

    @Test
    void getMessage_success() {
        UUID conversationId = UUID.randomUUID();
        UUID user1Id = UUID.randomUUID();

        when(conversationRepository.existsByIdAndParticipant(conversationId, user1Id)).thenReturn(true);

        Message message = Message.builder()
                .id(UUID.randomUUID())
                .senderId(user1Id)
                .content("hi")
                .createdAt(Instant.now())
                .build();

        Page<Message> page = new PageImpl<>(List.of(message));
        when(messageRepository.findByConversationIdOrderByCreatedAtDesc(eq(conversationId), any(Pageable.class))).thenReturn(page);

        Page<ChatMessageDTO> result = messageService.getMessages(conversationId, 0, 20, user1Id);

        assertThat(result.getContent()).hasSize(1);
        ChatMessageDTO dto = result.getContent().getFirst();
        assertThat(dto.senderId()).isEqualTo(user1Id);
        assertThat(dto.content()).isEqualTo("hi");
    }

    @Test
    void getMessage_noParticipant_throwsException() {
        UUID conversationId = UUID.randomUUID();
        UUID user1Id = UUID.randomUUID();

        when(conversationRepository.existsByIdAndParticipant(conversationId, user1Id)).thenReturn(false);
        assertThatThrownBy(() -> messageService.getMessages(conversationId, 0, 10, user1Id))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Not a participant of this conversation");
    }

    @Test
    void resolveCurrentUserId_success() {
        Authentication authentication = Mockito.mock(Authentication.class);
        when(authentication.getName()).thenReturn("user");

        UUID userId = UUID.randomUUID();
        User user = User.builder().id(userId).build();
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));

        UUID result = invokeResolveCurrentUserId(authentication);
        assertThat(result).isEqualTo(userId);
    }

    @Test
    void resolveCurrentUserId_userNotFound_throwsException() {
        Authentication authentication = Mockito.mock(Authentication.class);
        when(authentication.getName()).thenReturn("user");

        when(userRepository.findByUsername("user")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> invokeResolveCurrentUserId(authentication))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Current user not found in DB");
    }

    private UUID invokeResolveCurrentUserId(Authentication auth) {
        try {
            var method = MessageService.class.getDeclaredMethod("resolveCurrentUserId", Authentication.class);
            method.setAccessible(true);
            return (UUID) method.invoke(messageService, auth);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (InvocationTargetException e) {
            if (e.getTargetException() instanceof RuntimeException) {
                throw (RuntimeException) e.getTargetException();
            }
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}