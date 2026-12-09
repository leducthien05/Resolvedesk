package com.resolvedesk.ticket.dto;

import com.resolvedesk.ticket.entity.enums.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTicketStatusRequest(

        @NotNull(message = "Status is required")
        TicketStatus status
) {
}