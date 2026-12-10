package com.resolvedesk.notification.repository;

import com.resolvedesk.notification.entity.Notification;
import com.resolvedesk.notification.entity.enums.NotificationTargetRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.UUID;

public interface NotificationRepository
        extends JpaRepository<Notification, UUID> {

    Page<Notification> findByTargetRoleOrderByCreatedAtDesc(
            NotificationTargetRole targetRole,
            Pageable pageable
    );

    @Query("""
        SELECT n
        FROM Notification n
        WHERE n.targetRole = :targetRole
           OR n.recipientUserId = :userId
        ORDER BY n.createdAt DESC
        """)
    Page<Notification> findAgentInbox(
            @Param("userId") UUID userId,
            @Param("targetRole") NotificationTargetRole targetRole,
            Pageable pageable
    );
}