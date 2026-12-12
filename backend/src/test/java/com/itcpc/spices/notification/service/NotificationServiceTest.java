package com.itcpc.spices.notification.service;

import com.itcpc.spices.notification.dto.NotificationResponse;
import com.itcpc.spices.notification.entity.Notification;
import com.itcpc.spices.notification.entity.NotificationType;
import com.itcpc.spices.notification.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    NotificationRepository repository;

    @InjectMocks
    NotificationService notificationService;

    @Test
    void latestMapsNotificationsToResponses() {
        Notification n = new Notification();
        n.setId(1L);
        n.setType(NotificationType.PRICE_OPEN);
        n.setMessage("Open price for 2026-12-07: Rs 2500/kg");
        n.setCreatedAt(LocalDateTime.of(2026, 12, 7, 9, 0));
        when(repository.findTop20ByRecipientUserIdIsNullOrRecipientUserIdOrderByCreatedAtDesc(7L))
                .thenReturn(List.of(n));

        List<NotificationResponse> result = notificationService.latest(7L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).type()).isEqualTo(NotificationType.PRICE_OPEN);
        assertThat(result.get(0).message()).contains("2500");
    }

    @Test
    void latestReturnsEmptyListWhenNoNotifications() {
        when(repository.findTop20ByRecipientUserIdIsNullOrRecipientUserIdOrderByCreatedAtDesc(7L))
                .thenReturn(List.of());

        assertThat(notificationService.latest(7L)).isEmpty();
    }
}