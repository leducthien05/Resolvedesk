package com.resolvedesk.ticket.dto;

import com.resolvedesk.ticket.entity.enums.TicketPriority;
import com.resolvedesk.ticket.entity.enums.TicketStatus;

import java.time.Instant;
import java.util.UUID;

public record TicketResponse(
        UUID id,
        Long ticketNumber,
        String title,
        String description,
        TicketStatus status,
        TicketPriority priority,
        UUID createdByUserId,
        UUID assignedAgentId,
        Instant createdAt,
        Instant updatedAt
) {
}