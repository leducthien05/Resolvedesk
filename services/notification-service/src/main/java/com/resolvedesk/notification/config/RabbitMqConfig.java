package com.resolvedesk.notification.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJavaTypeMapper.TypePrecedence;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String TICKET_EXCHANGE =
            "resolvedesk.ticket";

    public static final String NOTIFICATION_QUEUE =
            "resolvedesk.notification";

    public static final String TICKET_ASSIGNED_QUEUE =
            "resolvedesk.notification.ticket-assigned";

    public static final String TICKET_CREATED_ROUTING_KEY =
            "ticket.created";

    public static final String TICKET_ASSIGNED_ROUTING_KEY =
            "ticket.assigned";


    @Bean
    public TopicExchange ticketExchange() {
        return new TopicExchange(TICKET_EXCHANGE);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(NOTIFICATION_QUEUE, true);
    }

    @Bean
    public Queue ticketAssignedQueue() {
        return new Queue(TICKET_ASSIGNED_QUEUE, true);
    }

    @Bean
    public Binding ticketCreatedBinding(
            @Qualifier("notificationQueue") Queue notificationQueue,
            TopicExchange ticketExchange
    ) {
        return BindingBuilder
                .bind(notificationQueue)
                .to(ticketExchange)
                .with(TICKET_CREATED_ROUTING_KEY);
    }

    @Bean
    public Binding ticketAssignedBinding(
            @Qualifier("ticketAssignedQueue") Queue ticketAssignedQueue,
            TopicExchange ticketExchange
    ) {
        // Queue này chỉ nhận event ticket.assigned.
        return BindingBuilder
                .bind(ticketAssignedQueue)
                .to(ticketExchange)
                .with(TICKET_ASSIGNED_ROUTING_KEY);
    }

    @Bean
    public MessageConverter rabbitMessageConverter() {
        JacksonJsonMessageConverter converter =
                new JacksonJsonMessageConverter();

        // Notification Service tự đọc JSON thành DTO của chính nó.
        converter.setTypePrecedence(TypePrecedence.INFERRED);

        return converter;
    }

}
