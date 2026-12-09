package com.resolvedesk.ticket.dto;

import java.time.Instant;
import java.util.UUID;

public record TicketCommentResponse(
        UUID id,
        UUID ticketId,
        UUID authorUserId,
        String content,
        boolean internalNote,
        Instant createdAt,
        Instant updatedAt
) {
}