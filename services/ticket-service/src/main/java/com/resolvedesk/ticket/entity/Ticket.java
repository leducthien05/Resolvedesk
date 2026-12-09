package com.resolvedesk.ticket.entity;

import com.resolvedesk.ticket.entity.enums.TicketPriority;
import com.resolvedesk.ticket.entity.enums.TicketStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(
            name = "ticket_number",
            nullable = false,
            unique = true,
            insertable = false,
            updatable = false
    )
    private Long ticketNumber;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketPriority priority;

    @Column(name = "created_by_user_id", nullable = false, updatable = false)
    private UUID createdByUserId;

    @Column(name = "assigned_agent_id")
    private UUID assignedAgentId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Ticket() {
    }

    public Ticket(
            String title,
            String description,
            TicketPriority priority,
            UUID createdByUserId
    ) {
        this.title = title;
        this.description = description;
        this.status = TicketStatus.OPEN;
        this.priority = priority == null ? TicketPriority.MEDIUM : priority;
        this.createdByUserId = createdByUserId;
    }

    public UUID getId() {
        return id;
    }

    public Long getTicketNumber() {
        return ticketNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public UUID getCreatedByUserId() {
        return createdByUserId;
    }

    public UUID getAssignedAgentId() {
        return assignedAgentId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void assignTo(UUID agentId) {
        this.assignedAgentId = agentId;
        this.status = TicketStatus.IN_PROGRESS;
    }

    public void changeStatus(TicketStatus status) {
        this.status = status;
    }
}