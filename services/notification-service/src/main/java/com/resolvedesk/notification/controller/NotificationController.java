package com.resolvedesk.notification.controller;

import com.resolvedesk.notification.dto.NotificationResponse;
import com.resolvedesk.notification.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.security.core.Authentication;

import java.util.UUID;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService
    ) {
        this.notificationService = notificationService;
    }

    @GetMapping
    @PreAuthorize("hasRole('AGENT') or hasRole('ADMIN')")
    public Page<NotificationResponse> getMyNotifications(
            Authentication authentication,
            Pageable pageable
    ) {
        // JwtAuthenticationFilter đã đặt userId từ JWT vào SecurityContext.
        UUID currentUserId = UUID.fromString(authentication.getName());

        return notificationService.getAgentNotifications(currentUserId, pageable);
    }

    @PatchMapping("/{notificationId}/read")
    @PreAuthorize("hasRole('AGENT') or hasRole('ADMIN')")
    public NotificationResponse markAsRead(
            @PathVariable UUID notificationId,
            Authentication authentication
    ) {
        UUID currentUserId = UUID.fromString(authentication.getName());

        return notificationService.markAsRead(currentUserId, notificationId);
    }
}
