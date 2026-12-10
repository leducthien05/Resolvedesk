package com.resolvedesk.ticket.event;

import java.time.Instant;
import java.util.UUID;

public record TicketCreatedEvent(
        UUID ticketId,
        Long ticketNumber,
        UUID customerUserId,
        String title,
        String priority,
        Instant occurredAt
) {
}