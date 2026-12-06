package com.itcpc.spices.notification.controller;

import com.itcpc.spices.common.dto.ApiResponse;
import com.itcpc.spices.notification.dto.NotificationResponse;
import com.itcpc.spices.notification.service.NotificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ApiResponse<List<NotificationResponse>> latest() {
        return ApiResponse.ok(notificationService.latest());
    }
}