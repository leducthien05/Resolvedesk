package com.resolvedesk.notification.entity;

import com.resolvedesk.notification.entity.enums.NotificationTargetRole;
import com.resolvedesk.notification.entity.enums.NotificationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 50)
    private NotificationType eventType;

    @Column(name = "recipient_user_id")
    private UUID recipientUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_role", length = 20)
    private NotificationTargetRole targetRole;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "reference_type", nullable = false, length = 50)
    private String referenceType;

    @Column(name = "reference_id", nullable = false)
    private UUID referenceId;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "read_at")
    private Instant readAt;

    protected Notification() {
    }

    public Notification(
            NotificationType eventType,
            NotificationTargetRole targetRole,
            String title,
            String content,
            String referenceType,
            UUID referenceId
    ) {
        this.eventType = eventType;
        this.targetRole = targetRole;
        this.title = title;
        this.content = content;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.read = false;
    }

    public Notification(
            NotificationType eventType,
            UUID recipientUserId,
            String title,
            String content,
            String referenceType,
            UUID referenceId
    ) {
        this.eventType = eventType;

        // Thông báo riêng cho một người dùng, ví dụ agent được giao ticket.
        this.recipientUserId = recipientUserId;
        this.targetRole = null;

        this.title = title;
        this.content = content;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.read = false;
    }

    public UUID getId() {
        return id;
    }

    public NotificationType getEventType() {
        return eventType;
    }

    public UUID getRecipientUserId() {
        return recipientUserId;
    }

    public NotificationTargetRole getTargetRole() {
        return targetRole;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public UUID getReferenceId() {
        return referenceId;
    }

    public boolean isRead() {
        return read;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getReadAt() {
        return readAt;
    }

    public void markAsRead() {
        this.read = true;
        this.readAt = Instant.now();
    }
}