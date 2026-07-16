package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.ConversationParticipant;
import com.sportbike.marketplace.entity.id.ConversationParticipantId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ConversationParticipantRepository extends JpaRepository<ConversationParticipant, ConversationParticipantId> {
    boolean existsByConversation_IdAndUser_Id(UUID conversationId, UUID userId);
    List<ConversationParticipant> findByUser_IdOrderByConversation_UpdatedAtDesc(UUID userId);
    List<ConversationParticipant> findByConversation_Id(UUID conversationId);
}
