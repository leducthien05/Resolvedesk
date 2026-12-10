package com.resolvedesk.notification.event;

import java.time.Instant;
import java.util.UUID;

// Dữ liệu Notification Service cần khi một ticket được giao cho Agent.
public record TicketAssignedMessage(
        UUID ticketId,
        Long ticketNumber,
        UUID assignedAgentId,
        String title,
        Instant occurredAt
) {
}