package com.itcpc.spices.notification.service;

import com.itcpc.spices.pricing.PriceChangedEvent;
import com.itcpc.spices.pricing.PriceUpdateMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class PriceBroadCastertmp {

    private final SimpMessagingTemplate messaging;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    void on(PriceChangedEvent event) {
        messaging.convertAndSend("/topic/prices", new PriceUpdateMessage(
                event.priceDate().toString(),
                event.openPrice(),
                event.closePrice()));
    }
}