package com.itcpc.spices.notification.service;

import com.itcpc.spices.notification.entity.Notification;
import com.itcpc.spices.notification.entity.NotificationType;
import com.itcpc.spices.notification.repository.NotificationRepository;
import com.itcpc.spices.payment.events.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PaymentNotificationListener {
    private final NotificationRepository repository;
    public PaymentNotificationListener(NotificationRepository repository) { this.repository = repository; }

    private void save(Long sellerId, String message, NotificationType type) {
        Notification notification = new Notification();
        notification.setRecipientUserId(sellerId);
        notification.setType(type);
        notification.setMessage(message);
        repository.save(notification);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onRequested(WithdrawalRequestedEvent event) {
        save(event.sellerId(), "Withdrawal requested: " + event.referenceId() + " amount Rs " + event.amount(), NotificationType.WITHDRAWAL_REQUESTED);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onSuccess(WithdrawalSucceededEvent event) {
        save(event.sellerId(), "Withdrawal successful: " + event.referenceId() + " amount Rs " + event.amount(), NotificationType.WITHDRAWAL_SUCCESS);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onFailed(WithdrawalFailedEvent event) {
        save(event.sellerId(), "Withdrawal failed: " + event.referenceId() + ". Reserved funds were returned to your wallet.", NotificationType.WITHDRAWAL_FAILED);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onWalletCredited(WalletCreditedEvent event) {
        save(event.sellerId(), "Your wallet was credited Rs " + event.amount() + " for " + event.sourceReference(), NotificationType.WALLET_CREDITED);
    }
}
