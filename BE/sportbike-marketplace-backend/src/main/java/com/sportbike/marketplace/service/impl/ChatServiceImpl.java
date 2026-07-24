package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.ChatService;


import com.sportbike.marketplace.dto.ChatDtos;
import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.entity.BicycleListing;
import com.sportbike.marketplace.entity.Conversation;
import com.sportbike.marketplace.entity.ConversationParticipant;
import com.sportbike.marketplace.entity.Message;
import com.sportbike.marketplace.entity.User;
import com.sportbike.marketplace.entity.id.ConversationParticipantId;
import com.sportbike.marketplace.enums.MediaType;
import com.sportbike.marketplace.enums.NotificationType;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.exception.ResourceNotFoundException;
import com.sportbike.marketplace.mapper.ChatMapper;
import com.sportbike.marketplace.repository.BicycleListingRepository;
import com.sportbike.marketplace.repository.ConversationParticipantRepository;
import com.sportbike.marketplace.repository.ConversationRepository;
import com.sportbike.marketplace.repository.MessageRepository;
import com.sportbike.marketplace.repository.UserRepository;
import com.sportbike.marketplace.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {
    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final BicycleListingRepository listingRepository;
    private final ChatMapper chatMapper;
    private final NotificationService notificationService;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public ChatDtos.ConversationResponse create(UUID currentUserId,
                                                ChatDtos.CreateConversationRequest request) {
        if (currentUserId.equals(request.recipientUserId())) {
            throw new BusinessException("Không thể tạo hội thoại với chính mình");
        }
        User current = user(currentUserId);
        User recipient = user(request.recipientUserId());
        BicycleListing listing = request.listingId() == null ? null : listingRepository
                .findById(request.listingId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tin đăng"));
        Conversation conversation = new Conversation();
        conversation.setListing(listing);
        conversation = conversationRepository.save(conversation);
        addParticipant(conversation, current);
        addParticipant(conversation, recipient);
        return chatMapper.toResponse(conversation);
    }

    @Transactional(readOnly = true)
    public List<ChatDtos.ConversationResponse> mine(UUID userId) {
        return participantRepository.findByUser_IdOrderByConversation_UpdatedAtDesc(userId).stream()
                .map(ConversationParticipant::getConversation).map(chatMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CommonDtos.PageResponse<ChatDtos.MessageResponse> messages(UUID userId,
                                                                      UUID conversationId,
                                                                      int page, int size) {
        requireParticipant(conversationId, userId);
        return CommonDtos.PageResponse.from(messageRepository.findByConversation_IdOrderBySentAtDesc(
                conversationId, PageRequest.of(page, size)), chatMapper::toResponse);
    }

    @Transactional
    public ChatDtos.MessageResponse send(UUID senderId, UUID conversationId,
                                         ChatDtos.SendMessageRequest request) {
        requireParticipant(conversationId, senderId);
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hội thoại"));
        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(user(senderId));
        message.setContent(request.content());
        message.setMessageType(request.messageType() == null ? MediaType.TEXT : request.messageType());
        message.setAttachmentUrl(request.attachmentUrl());
        message.setSentAt(LocalDateTime.now());
        Message savedMessage = messageRepository.save(message);
        conversation.setActive(true);
        conversationRepository.save(conversation);

        ChatDtos.MessageResponse response = chatMapper.toResponse(savedMessage);
        messagingTemplate.convertAndSend("/topic/conversations/" + conversationId, response);
        participantRepository.findByConversation_Id(conversationId).stream()
                .filter(item -> !item.getUser().getId().equals(senderId) && !item.isMuted())
                .forEach(item -> notificationService.send(item.getUser(), "Tin nhắn mới",
                        savedMessage.getSender().getFullName() + ": " + truncate(savedMessage.getContent()),
                        NotificationType.MESSAGE, conversationId));
        return response;
    }

    private void addParticipant(Conversation conversation, User user) {
        ConversationParticipant participant = new ConversationParticipant();
        participant.setId(new ConversationParticipantId(conversation.getId(), user.getId()));
        participant.setConversation(conversation);
        participant.setUser(user);
        participant.setJoinedAt(LocalDateTime.now());
        participantRepository.save(participant);
    }

    private void requireParticipant(UUID conversationId, UUID userId) {
        if (!participantRepository.existsByConversation_IdAndUser_Id(conversationId, userId)) {
            throw new BusinessException("Bạn không thuộc hội thoại này", HttpStatus.FORBIDDEN);
        }
    }

    private User user(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
    }

    private String truncate(String value) {
        return value.length() <= 80 ? value : value.substring(0, 77) + "...";
    }
}
