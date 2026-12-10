package com.resolvedesk.ticket.event;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class TicketEventPublisher {

    public static final String TICKET_EXCHANGE = "resolvedesk.ticket";
    public static final String TICKET_CREATED_ROUTING_KEY = "ticket.created";
    public static final String TICKET_ASSIGNED_ROUTING_KEY = "ticket.assigned";

    private final RabbitTemplate rabbitTemplate;

    public TicketEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishTicketCreated(TicketCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                TICKET_EXCHANGE,
                TICKET_CREATED_ROUTING_KEY,
                event
        );
    }

    public void publishTicketAssigned(
            TicketAssignedEvent event
    ) {
        // Gửi event tới cùng ticket exchange,
        // nhưng dùng routing key riêng cho hành động assign.
        rabbitTemplate.convertAndSend(
                TICKET_EXCHANGE,
                TICKET_ASSIGNED_ROUTING_KEY,
                event
        );
    }
}