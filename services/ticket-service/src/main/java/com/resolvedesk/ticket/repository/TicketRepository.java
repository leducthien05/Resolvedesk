package com.resolvedesk.ticket.repository;

import com.resolvedesk.ticket.entity.Ticket;
import com.resolvedesk.ticket.entity.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {

    Optional<Ticket> findByTicketNumber(Long ticketNumber);

    Page<Ticket> findByCreatedByUserId(UUID createdByUserId, Pageable pageable);

    Page<Ticket> findByAssignedAgentId(UUID assignedAgentId, Pageable pageable);

    Page<Ticket> findByStatus(TicketStatus status, Pageable pageable);

    Page<Ticket> findByStatusAndAssignedAgentIdIsNull(
            TicketStatus status,
            Pageable pageable
    );
}