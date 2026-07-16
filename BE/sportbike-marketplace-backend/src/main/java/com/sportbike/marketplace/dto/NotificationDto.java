package com.sportbike.marketplace.dto;

import com.sportbike.marketplace.enums.NotificationType;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationDto(UUID id, String title, String content,
                              NotificationType type, UUID referenceId,
                              boolean read, LocalDateTime createdAt,
                              LocalDateTime readAt) {
}
