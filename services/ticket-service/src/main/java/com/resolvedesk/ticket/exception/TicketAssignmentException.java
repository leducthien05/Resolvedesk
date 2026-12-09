package com.resolvedesk.ticket.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class TicketAssignmentException extends RuntimeException {

    public TicketAssignmentException(String message) {
        super(message);
    }
}