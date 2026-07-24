package com.sportbike.marketplace.service;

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
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ChatService {
    ChatDtos.ConversationResponse create(UUID currentUserId,
                                                ChatDtos.CreateConversationRequest request);
    List<ChatDtos.ConversationResponse> mine(UUID userId);
    CommonDtos.PageResponse<ChatDtos.MessageResponse> messages(UUID userId,
                                                                      UUID conversationId,
                                                                      int page, int size);
    ChatDtos.MessageResponse send(UUID senderId, UUID conversationId,
                                         ChatDtos.SendMessageRequest request);
}
