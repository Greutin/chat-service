package com.dbakanov.chatapp.chat.repository;

import com.dbakanov.chatapp.chat.entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {
    Optional<Conversation> findByUser1IdAndUser2Id(UUID user1Id, UUID user2Id);

    @Query("""
                SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END
                FROM Conversation c
                WHERE c.id = :conversationId AND (c.user1Id = :userId OR c.user2Id = :userId)
            """)
    boolean existsByIdAndParticipant(@Param("conversationId") UUID conversationId, @Param("userId") UUID userId);

    Page<Conversation> findConversationsByUser1IdOrUser2Id(UUID user1Id, UUID user2Id, Pageable pageable);

    Optional<Conversation> findConversationByUser1IdAndUser2Id(UUID user1Id, UUID user2Id);
}
