package com.resolvedesk.notification.service;

import com.resolvedesk.notification.entity.Notification;
import com.resolvedesk.notification.entity.enums.NotificationTargetRole;
import com.resolvedesk.notification.entity.enums.NotificationType;
import com.resolvedesk.notification.event.TicketCreatedMessage;
import com.resolvedesk.notification.repository.NotificationRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import com.resolvedesk.notification.dto.NotificationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.resolvedesk.notification.exception.NotificationNotFoundException;
import com.resolvedesk.notification.entity.enums.NotificationType;
import com.resolvedesk.notification.event.TicketAssignedMessage;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository
    ) {
        this.notificationRepository = notificationRepository;
    }

    public void handleTicketCreated(TicketCreatedMessage message) {
        // Ticket mới chưa được phân công cho agent cụ thể.
        // Vì vậy thông báo được gửi tới nhóm AGENT, không phải một user duy nhất.
        Notification notification = new Notification(
                NotificationType.TICKET_CREATED,
                NotificationTargetRole.AGENT,
                "New ticket #" + message.ticketNumber(),
                "Ticket \"" + message.title()
                        + "\" was created with priority "
                        + message.priority() + ".",
                "TICKET",
                message.ticketId()
        );

        // Lưu notification để Agent dashboard có thể lấy ra sau này.
        notificationRepository.save(notification);
    }

    public void handleTicketAssigned(TicketAssignedMessage message) {
        Notification notification = new Notification(
                NotificationType.TICKET_ASSIGNED,

                // Chỉ agent được giao ticket mới là người nhận.
                message.assignedAgentId(),

                "Bạn được giao ticket #" + message.ticketNumber(),
                "Bạn vừa được giao xử lý ticket: " + message.title(),

                // Dùng để frontend sau này biết notification đang trỏ đến ticket nào.
                "TICKET",
                message.ticketId()
        );

        notificationRepository.save(notification);
    }

    public Page<NotificationResponse> getAgentNotifications(
            UUID currentUserId,
            Pageable pageable
    ) {
        return notificationRepository
                // Lấy thông báo chung cho AGENT và thông báo riêng của agent hiện tại.
                .findAgentInbox(currentUserId, NotificationTargetRole.AGENT, pageable)
                .map(NotificationResponse::from);
    }

    public NotificationResponse markAsRead(
            UUID currentUserId,
            UUID notificationId
    ) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotificationNotFoundException(notificationId));

        boolean isAgentGroupNotification =
                notification.getTargetRole() == NotificationTargetRole.AGENT;

        boolean isDirectRecipient =
                currentUserId.equals(notification.getRecipientUserId());

        // Agent được đọc notification chung của AGENT,
        // hoặc notification riêng gửi đúng tới ID của họ.
        if (!isAgentGroupNotification && !isDirectRecipient) {
            throw new AccessDeniedException(
                    "You do not have permission to update this notification"
            );
        }

        notification.markAsRead();

        // Entity đang nằm trong transaction nên JPA tự UPDATE nhờ dirty checking.
        return NotificationResponse.from(notification);
    }

    private NotificationResponse toResponse(
            Notification notification
    ) {
        // Chuyển entity database thành DTO dùng cho API/frontend.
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