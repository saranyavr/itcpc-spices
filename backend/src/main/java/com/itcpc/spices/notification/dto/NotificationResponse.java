package com.itcpc.spices.notification.dto;

import com.itcpc.spices.notification.entity.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(Long id, NotificationType type, String message, LocalDateTime createdAt) {
}