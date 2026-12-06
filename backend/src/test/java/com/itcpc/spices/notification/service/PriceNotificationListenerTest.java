package com.itcpc.spices.notification.service;

import com.itcpc.spices.notification.entity.Notification;
import com.itcpc.spices.notification.entity.NotificationType;
import com.itcpc.spices.notification.repository.NotificationRepository;
import com.itcpc.spices.pricing.PriceChangedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PriceNotificationListenerTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 7);

    @Mock
    NotificationRepository repository;

    @InjectMocks
    PriceNotificationListener listener;

    @Test
    void openPriceCreatesPriceOpenNotification() {
        listener.onPriceChanged(new PriceChangedEvent(DAY, new BigDecimal("2500"), null));

        Notification saved = captureSaved();
        assertThat(saved.getType()).isEqualTo(NotificationType.PRICE_OPEN);
        assertThat(saved.getMessage()).contains("2500");
    }

    @Test
    void closePriceCreatesPriceCloseNotification() {
        listener.onPriceChanged(new PriceChangedEvent(DAY, new BigDecimal("2500"), new BigDecimal("2650")));

        Notification saved = captureSaved();
        assertThat(saved.getType()).isEqualTo(NotificationType.PRICE_CLOSE);
        assertThat(saved.getMessage()).contains("2650");
    }

    private Notification captureSaved() {
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(captor.capture());
        return captor.getValue();
    }
}