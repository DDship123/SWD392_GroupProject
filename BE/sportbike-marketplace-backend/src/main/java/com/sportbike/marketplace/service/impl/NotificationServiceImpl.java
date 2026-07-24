package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.NotificationService;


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

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;

    @Transactional
    public void send(User recipient, String title, String content,
                     NotificationType type, UUID referenceId) {
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setReferenceId(referenceId);
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public CommonDtos.PageResponse<NotificationDto> getMine(UUID userId, int page, int size) {
        return CommonDtos.PageResponse.from(notificationRepository
                .findByRecipient_IdOrderByCreatedAtDesc(userId, PageRequest.of(page, size)), this::toDto);
    }

    @Transactional
    public NotificationDto markRead(UUID userId, UUID notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo"));
        if (!notification.getRecipient().getId().equals(userId)) {
            throw new ResourceNotFoundException("Không tìm thấy thông báo");
        }
        notification.setRead(true);
        notification.setReadAt(LocalDateTime.now());
        return toDto(notificationRepository.save(notification));
    }

    public long unreadCount(UUID userId) {
        return notificationRepository.countByRecipient_IdAndReadFalse(userId);
    }

    private NotificationDto toDto(Notification notification) {
        return new NotificationDto(notification.getId(), notification.getTitle(), notification.getContent(),
                notification.getType(), notification.getReferenceId(), notification.isRead(),
                notification.getCreatedAt(), notification.getReadAt());
    }
}
