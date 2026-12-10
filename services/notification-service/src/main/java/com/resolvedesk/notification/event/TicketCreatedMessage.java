package com.resolvedesk.notification.event;

import java.time.Instant;
import java.util.UUID;

public record TicketCreatedMessage(
        UUID ticketId,
        Long ticketNumber,
        UUID customerUserId,
        String title,
        String priority,
        Instant occurredAt
) {
}