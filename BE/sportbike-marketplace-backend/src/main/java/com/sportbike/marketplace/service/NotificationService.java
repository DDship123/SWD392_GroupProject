package com.sportbike.marketplace.service;

import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.NotificationDto;
import com.sportbike.marketplace.entity.Notification;
import com.sportbike.marketplace.entity.User;
import com.sportbike.marketplace.enums.NotificationType;
import com.sportbike.marketplace.exception.ResourceNotFoundException;
import com.sportbike.marketplace.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

public interface NotificationService {
    void send(User recipient, String title, String content,
                     NotificationType type, UUID referenceId);
    CommonDtos.PageResponse<NotificationDto> getMine(UUID userId, int page, int size);
    NotificationDto markRead(UUID userId, UUID notificationId);
    long unreadCount(UUID userId);
}
