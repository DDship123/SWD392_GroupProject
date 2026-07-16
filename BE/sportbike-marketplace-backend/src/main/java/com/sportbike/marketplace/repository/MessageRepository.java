package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
    Page<Message> findByConversation_IdOrderBySentAtDesc(UUID conversationId, Pageable pageable);
}
