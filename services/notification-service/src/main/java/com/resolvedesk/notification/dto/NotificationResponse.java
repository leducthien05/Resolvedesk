package com.resolvedesk.notification.dto;

import com.resolvedesk.notification.entity.enums.NotificationTargetRole;
import com.resolvedesk.notification.entity.enums.NotificationType;
import com.resolvedesk.notification.entity.Notification;
import java.time.Instant;
import java.util.UUID;

// API contract trả về cho Agent dashboard.
// Entity có thể thay đổi nội bộ, nhưng DTO giúp API ổn định.
public record NotificationResponse(
        UUID id,
        NotificationType eventType,
        UUID recipientUserId,
        NotificationTargetRole targetRole,
        String title,
        String content,
        String referenceType,
        UUID referenceId,
        boolean read,
        Instant createdAt,
        Instant readAt
) {
    public static NotificationResponse from(Notification notification) {
        // Chỉ chọn dữ liệu cần trả cho frontend.
        // Không trả trực tiếp Entity vì Entity thuộc tầng database.
        return new NotificationResponse(
                notification.getId(),
                notification.getEventType(),
                notification.getRecipientUserId(),
                notification.getTargetRole(),
                notification.getTitle(),
                notification.getContent(),
                notification.getReferenceType(),
                notification.getReferenceId(),
                notification.isRead(),
                notification.getCreatedAt(),
                notification.getReadAt()
        );
    }
}