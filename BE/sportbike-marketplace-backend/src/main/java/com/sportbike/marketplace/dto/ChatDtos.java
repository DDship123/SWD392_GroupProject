package com.sportbike.marketplace.dto;

import com.sportbike.marketplace.enums.MediaType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class ChatDtos {
    private ChatDtos() {
    }

    public record CreateConversationRequest(@NotNull UUID recipientUserId, UUID listingId) {
    }

    public record ConversationResponse(UUID id, UUID listingId, String listingTitle,
                                       List<ParticipantResponse> participants,
                                       boolean active, LocalDateTime updatedAt) {
    }

    public record ParticipantResponse(UUID userId, String fullName) {
    }

    public record SendMessageRequest(@NotBlank String content, MediaType messageType,
                                     String attachmentUrl) {
    }

    public record MessageResponse(UUID id, UUID conversationId, UUID senderId,
                                  String senderName, String content, MediaType messageType,
                                  String attachmentUrl, LocalDateTime sentAt,
                                  LocalDateTime readAt, boolean deleted) {
    }
}
