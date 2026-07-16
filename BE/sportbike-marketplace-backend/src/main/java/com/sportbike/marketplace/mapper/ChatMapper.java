package com.sportbike.marketplace.mapper;

import com.sportbike.marketplace.dto.ChatDtos;
import com.sportbike.marketplace.entity.Conversation;
import com.sportbike.marketplace.entity.Message;
import com.sportbike.marketplace.repository.ConversationParticipantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatMapper {
    private final ConversationParticipantRepository participantRepository;

    public ChatDtos.ConversationResponse toResponse(Conversation conversation) {
        var participants = participantRepository.findByConversation_Id(conversation.getId()).stream()
                .map(item -> new ChatDtos.ParticipantResponse(item.getUser().getId(),
                        item.getUser().getFullName())).toList();
        return new ChatDtos.ConversationResponse(conversation.getId(),
                conversation.getListing() == null ? null : conversation.getListing().getId(),
                conversation.getListing() == null ? null : conversation.getListing().getTitle(),
                participants, conversation.isActive(), conversation.getUpdatedAt());
    }

    public ChatDtos.MessageResponse toResponse(Message message) {
        return new ChatDtos.MessageResponse(message.getId(), message.getConversation().getId(),
                message.getSender().getId(), message.getSender().getFullName(), message.getContent(),
                message.getMessageType(), message.getAttachmentUrl(), message.getSentAt(),
                message.getReadAt(), message.isDeleted());
    }
}
