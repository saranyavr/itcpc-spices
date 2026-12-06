package com.itcpc.spices.notification.service;

import com.itcpc.spices.notification.entity.Notification;
import com.itcpc.spices.notification.entity.NotificationType;
import com.itcpc.spices.notification.repository.NotificationRepository;
import com.itcpc.spices.pricing.PriceChangedEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PriceNotificationListener {

    private final NotificationRepository repository;

    public PriceNotificationListener(NotificationRepository repository) {
        this.repository = repository;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onPriceChanged(PriceChangedEvent event) {
        Notification n = new Notification();
        if (event.closePrice() == null) {
            n.setType(NotificationType.PRICE_OPEN);
            n.setMessage("Open price for " + event.priceDate() + ": Rs " + event.openPrice() + "/kg");
        } else {
            n.setType(NotificationType.PRICE_CLOSE);
            n.setMessage("Close price for " + event.priceDate() + ": Rs " + event.closePrice()
                    + "/kg (open Rs " + event.openPrice() + ")");
        }
        repository.save(n);
    }
}