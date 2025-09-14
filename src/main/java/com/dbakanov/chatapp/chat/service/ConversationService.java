package com.dbakanov.chatapp.chat.service;

import com.dbakanov.chatapp.chat.dto.ConversationDTO;
import com.dbakanov.chatapp.chat.dto.CreateConversationRequest;
import com.dbakanov.chatapp.chat.dto.CreateConversationResponse;
import com.dbakanov.chatapp.chat.dto.SaveMessageRequest;
import com.dbakanov.chatapp.chat.entity.Conversation;
import com.dbakanov.chatapp.chat.producer.ChatMessageProducer;
import com.dbakanov.chatapp.chat.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationService {
    private final ConversationRepository conversationRepository;
    private final ChatMessageProducer chatMessageProducer;

    @Transactional
    public CreateConversationResponse createConversation(CreateConversationRequest req, UUID creatorId) {
        List<UUID> participants = new ArrayList<>(req.participantIds());

        if (!participants.contains(creatorId)) {
            participants.add(creatorId);
        }

        UUID participant1 = participants.get(0);
        UUID participant2 = participants.get(1);

        Optional<Conversation> exists = conversationRepository.findByUser1IdAndUser2Id(participant1, participant2);

        if (exists.isEmpty()) {
            exists = conversationRepository.findByUser1IdAndUser2Id(participant2, participant1);
        }

        if (exists.isPresent()) {
            Conversation conversation = exists.get();
            return mapToResponse(conversation);
        }

        Conversation conversation = Conversation.builder()
                .user1Id(participant1)
                .user2Id(participant2)
                .build();
        conversationRepository.save(conversation);

        if (req.initialMessage() != null && !req.initialMessage().isBlank()) {
            SaveMessageRequest saveMessageReq = new SaveMessageRequest(req.initialMessage(), Instant.now());
            chatMessageProducer.sendMessage(saveMessageReq, conversation.getId(), creatorId);
        }

        return mapToResponse(conversation);
    }

    private CreateConversationResponse mapToResponse(Conversation conv) {
        return new CreateConversationResponse(conv.getId(), conv.getUser1Id(), conv.getUser2Id(), conv.getCreatedAt());
    }

    public Page<ConversationDTO> getUserConversations(UUID userId, Pageable pageable) {
        return conversationRepository.findConversationsByUser1IdOrUser2Id(userId, userId, pageable)
                .map(this::mapToDTO);
    }

    private ConversationDTO mapToDTO(Conversation conv) {
        return new ConversationDTO(conv.getId(), conv.getId().toString(), conv.getCreatedAt());
    }
}
