package com.resolvedesk.ticket.event;

import java.time.Instant;
import java.util.UUID;

// Event công khai khi ticket đã được gán cho một Agent cụ thể.
public record TicketAssignedEvent(
        UUID ticketId,
        Long ticketNumber,
        UUID assignedAgentId,
        String title,
        Instant occurredAt
) {
}