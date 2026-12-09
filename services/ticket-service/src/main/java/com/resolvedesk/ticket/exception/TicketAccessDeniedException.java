package com.resolvedesk.ticket.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class TicketAccessDeniedException extends RuntimeException {

    public TicketAccessDeniedException() {
        super("You do not have permission to access this ticket");
    }
}