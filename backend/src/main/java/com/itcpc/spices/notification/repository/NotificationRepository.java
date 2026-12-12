package com.itcpc.spices.notification.repository;

import com.itcpc.spices.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findTop20ByOrderByCreatedAtDesc();
    List<Notification> findTop20ByRecipientUserIdIsNullOrRecipientUserIdOrderByCreatedAtDesc(
            Long recipientUserId
    );
}