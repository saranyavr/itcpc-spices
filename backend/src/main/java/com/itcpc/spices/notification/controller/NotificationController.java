
package com.itcpc.spices.notification.controller;

import com.itcpc.spices.common.dto.ApiResponse;
import com.itcpc.spices.notification.dto.NotificationResponse;
import com.itcpc.spices.notification.service.NotificationService;
import com.itcpc.spices.user.UserIdentityLookup;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserIdentityLookup userIdentityLookup;

    public NotificationController(
            NotificationService notificationService,
            UserIdentityLookup userIdentityLookup) {
        this.notificationService = notificationService;
        this.userIdentityLookup = userIdentityLookup;
    }

    @GetMapping
    public ApiResponse<List<NotificationResponse>> latest(
            @AuthenticationPrincipal UserDetails principal) {

        Long userId = userIdentityLookup.findUserIdByUsername(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return ApiResponse.ok(notificationService.latest(userId));
    }
}
