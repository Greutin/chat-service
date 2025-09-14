package com.dbakanov.chatapp.chat.service;

import com.dbakanov.chatapp.chat.dto.ChatMessageDTO;
import com.dbakanov.chatapp.chat.dto.SaveMessageRequest;
import com.dbakanov.chatapp.chat.dto.SaveMessageResponse;
import com.dbakanov.chatapp.chat.entity.Conversation;
import com.dbakanov.chatapp.chat.entity.Message;
import com.dbakanov.chatapp.chat.entity.MessageStatus;
import com.dbakanov.chatapp.chat.repository.ConversationRepository;
import com.dbakanov.chatapp.chat.repository.MessageRepository;
import com.dbakanov.chatapp.common.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {
    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;


    @Transactional
    public SaveMessageResponse saveMessage(UUID convId, SaveMessageRequest req, UUID senderId) {
        Conversation conversation = conversationRepository.findById(convId)
                .orElseThrow(() ->
                {
                    log.warn("Conversation with id {} not found", convId);
                    return new RuntimeException("conversation not found");
                });

        Message message = Message.builder()
                .conversation(conversation)
                .senderId(senderId)
                .content(req.content())
                .status(MessageStatus.SENT)
                .build();

        messageRepository.save(message);

        return new SaveMessageResponse(
                senderId,
                req.content(),
                req.createdAt() != null ? req.createdAt() : Instant.now()
        );
    }

    public Page<ChatMessageDTO> getMessages(UUID conversationId, int page, int size, UUID currentUserId) {
        boolean participant = conversationRepository.existsByIdAndParticipant(conversationId, currentUserId);
        if (!participant) {
            throw new AccessDeniedException("Not a participant of this conversation");
        }

        var pageable = PageRequest.of(page, size);
        Page<Message> messages = messageRepository.findByConversationIdOrderByCreatedAtDesc(conversationId, pageable);

        return messages.map(this::mapToDto);
    }

    private ChatMessageDTO mapToDto(Message message) {
        return new ChatMessageDTO(
                message.getId(),
                message.getSenderId(),
                message.getContent(),
                message.getCreatedAt()
        );
    }
}
