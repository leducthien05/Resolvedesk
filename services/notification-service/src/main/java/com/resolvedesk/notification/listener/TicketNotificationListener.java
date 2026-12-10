package com.resolvedesk.notification.listener;

import com.resolvedesk.notification.config.RabbitMqConfig;
import com.resolvedesk.notification.event.TicketCreatedMessage;
import com.resolvedesk.notification.service.NotificationService;
import com.resolvedesk.notification.service.EmailNotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import com.resolvedesk.notification.config.RabbitMqConfig;
import com.resolvedesk.notification.event.TicketAssignedMessage;

@Component
public class TicketNotificationListener {

    private final NotificationService notificationService;
    private final EmailNotificationService emailNotificationService;

    public TicketNotificationListener(
            NotificationService notificationService,
            EmailNotificationService emailNotificationService
    ) {
        this.notificationService = notificationService;
        this.emailNotificationService = emailNotificationService;
    }

    @RabbitListener(queues = RabbitMqConfig.TICKET_ASSIGNED_QUEUE)
    public void handleTicketAssigned(TicketAssignedMessage message) {
        // Event này được gửi khi một ticket đã được giao cho agent.
        notificationService.handleTicketAssigned(message);
        emailNotificationService.send("ResolveDesk: ticket assigned", "Ticket #" + message.ticketNumber() + " was assigned: " + message.title());
    }

    @RabbitListener(queues = RabbitMqConfig.NOTIFICATION_QUEUE)
    public void handleTicketCreated(TicketCreatedMessage message) {
        // Listener chỉ nhận message rồi chuyển phần nghiệp vụ cho service.
        notificationService.handleTicketCreated(message);
        emailNotificationService.send("ResolveDesk: new ticket", "Ticket #" + message.ticketNumber() + " was created: " + message.title());
    }
}
