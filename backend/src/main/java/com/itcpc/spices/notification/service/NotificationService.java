package com.itcpc.spices.notification.service;

import com.itcpc.spices.notification.dto.NotificationResponse;
import com.itcpc.spices.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> latest() {
        return repository.findTop20ByOrderByCreatedAtDesc().stream()
                .map(n -> new NotificationResponse(n.getId(), n.getType(), n.getMessage(), n.getCreatedAt()))
                .toList();
    }
}