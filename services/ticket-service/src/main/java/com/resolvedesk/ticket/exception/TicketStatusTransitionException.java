package com.resolvedesk.ticket.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class TicketStatusTransitionException extends RuntimeException {

    public TicketStatusTransitionException(String message) {
        super(message);
    }
}