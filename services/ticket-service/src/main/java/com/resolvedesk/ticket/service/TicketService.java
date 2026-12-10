package com.resolvedesk.ticket.service;

import com.resolvedesk.ticket.dto.CreateTicketRequest;
import com.resolvedesk.ticket.dto.TicketResponse;
import com.resolvedesk.ticket.entity.Ticket;
import com.resolvedesk.ticket.repository.TicketRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;
import com.resolvedesk.ticket.event.TicketAssignedEvent;

import java.time.Instant;
import com.resolvedesk.ticket.entity.enums.TicketStatus;
import com.resolvedesk.ticket.exception.TicketAssignmentException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.resolvedesk.ticket.dto.CreateTicketCommentRequest;
import com.resolvedesk.ticket.dto.TicketCommentResponse;
import com.resolvedesk.ticket.entity.TicketComment;
import com.resolvedesk.ticket.exception.TicketAccessDeniedException;
import com.resolvedesk.ticket.exception.TicketNotFoundException;
import com.resolvedesk.ticket.repository.TicketCommentRepository;
import com.resolvedesk.ticket.dto.UpdateTicketStatusRequest;
import com.resolvedesk.ticket.exception.TicketStatusTransitionException;
import com.resolvedesk.ticket.event.TicketCreatedEvent;
import com.resolvedesk.ticket.event.TicketEventPublisher;

@Service
@Transactional
public class TicketService {

    private final TicketRepository ticketRepository;
    private final EntityManager entityManager;
    private final TicketCommentRepository ticketCommentRepository;
    private final TicketEventPublisher ticketEventPublisher;

    public TicketService(
            TicketRepository ticketRepository,
            TicketCommentRepository ticketCommentRepository,
            EntityManager entityManager,
            TicketEventPublisher ticketEventPublisher
    ) {
        this.ticketRepository = ticketRepository;
        this.ticketCommentRepository = ticketCommentRepository;
        this.entityManager = entityManager;
        this.ticketEventPublisher = ticketEventPublisher;
    }

    public TicketResponse createTicket(
            UUID authenticatedUserId,
            CreateTicketRequest request
    ) {
        Ticket ticket = new Ticket(
                request.title().trim(),
                request.description().trim(),
                request.priority(),
                authenticatedUserId
        );

        Ticket savedTicket = ticketRepository.saveAndFlush(ticket);

        entityManager.refresh(savedTicket);
        ticketEventPublisher.publishTicketCreated(
                new TicketCreatedEvent(
                        savedTicket.getId(),
                        savedTicket.getTicketNumber(),
                        savedTicket.getCreatedByUserId(),
                        savedTicket.getTitle(),
                        savedTicket.getPriority().name(),
                        savedTicket.getCreatedAt()
                )
        );

        return toResponse(savedTicket);
    }

    public Page<TicketResponse> getMyTickets(
            UUID authenticatedUserId,
            Pageable pageable
    ) {
        return ticketRepository
                .findByCreatedByUserId(authenticatedUserId, pageable)
                .map(this::toResponse);
    }

    public Page<TicketResponse> getAssignedTickets(
            UUID authenticatedAgentId,
            Pageable pageable
    ) {
        return ticketRepository
                .findByAssignedAgentId(authenticatedAgentId, pageable)
                .map(this::toResponse);
    }

    public TicketResponse assignTicketToMe(
            UUID authenticatedAgentId,
            UUID ticketId
    ) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        if (ticket.getAssignedAgentId() != null) {
            throw new TicketAssignmentException(
                    "Ticket has already been assigned"
            );
        }

        if (ticket.getStatus() != TicketStatus.OPEN) {
            throw new TicketAssignmentException(
                    "Only an OPEN ticket can be assigned"
            );
        }

        ticket.assignTo(authenticatedAgentId);
        ticketEventPublisher.publishTicketAssigned(
                new TicketAssignedEvent(
                        ticket.getId(),
                        ticket.getTicketNumber(),

                        // Agent vừa nhận ticket sẽ là người nhận notification riêng.
                        authenticatedAgentId,

                        ticket.getTitle(),

                        // Ghi nhận thời điểm event xảy ra.
                        Instant.now()
                )
        );

        return toResponse(ticket);
    }

    public TicketCommentResponse addPublicComment(
            UUID authenticatedUserId,
            UUID ticketId,
            CreateTicketCommentRequest request
    ) {
        Ticket ticket = findTicket(ticketId);

        ensureTicketParticipant(ticket, authenticatedUserId);

        TicketComment comment = new TicketComment(
                ticket,
                authenticatedUserId,
                request.content().trim(),
                false
        );

        TicketComment savedComment = ticketCommentRepository.save(comment);

        return toCommentResponse(savedComment);
    }

    public Page<TicketCommentResponse> getTicketComments(
            UUID authenticatedUserId,
            UUID ticketId,
            Pageable pageable
    ) {
        Ticket ticket = findTicket(ticketId);

        if (ticket.getCreatedByUserId().equals(authenticatedUserId)) {
            return ticketCommentRepository
                    .findByTicket_IdAndInternalNoteFalse(ticketId, pageable)
                    .map(this::toCommentResponse);
        }

        if (authenticatedUserId.equals(ticket.getAssignedAgentId())) {
            return ticketCommentRepository
                    .findByTicket_Id(ticketId, pageable)
                    .map(this::toCommentResponse);
        }

        throw new TicketAccessDeniedException();
    }

    private Ticket findTicket(UUID ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));
    }

    private void ensureTicketParticipant(
            Ticket ticket,
            UUID authenticatedUserId
    ) {
        boolean isTicketOwner =
                ticket.getCreatedByUserId().equals(authenticatedUserId);

        boolean isAssignedAgent =
                authenticatedUserId.equals(ticket.getAssignedAgentId());

        if (!isTicketOwner && !isAssignedAgent) {
            throw new TicketAccessDeniedException();
        }
    }

    private TicketCommentResponse toCommentResponse(
            TicketComment comment
    ) {
        return new TicketCommentResponse(
                comment.getId(),
                comment.getTicket().getId(),
                comment.getAuthorUserId(),
                comment.getContent(),
                comment.isInternalNote(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }

    public TicketResponse updateTicketStatus(
            UUID authenticatedAgentId,
            UUID ticketId,
            UpdateTicketStatusRequest request
    ) {
        Ticket ticket = findTicket(ticketId);

        if (!authenticatedAgentId.equals(ticket.getAssignedAgentId())) {
            throw new TicketAccessDeniedException();
        }

        TicketStatus currentStatus = ticket.getStatus();
        TicketStatus nextStatus = request.status();

        ensureValidStatusTransition(currentStatus, nextStatus);

        ticket.changeStatus(nextStatus);

        return toResponse(ticket);
    }

    private TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTicketNumber(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getStatus(),
                ticket.getPriority(),
                ticket.getCreatedByUserId(),
                ticket.getAssignedAgentId(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }

    private void ensureValidStatusTransition(
            TicketStatus currentStatus,
            TicketStatus nextStatus
    ) {
        boolean isAllowed = switch (currentStatus) {
            case OPEN -> nextStatus == TicketStatus.IN_PROGRESS;

            case IN_PROGRESS ->
                    nextStatus == TicketStatus.WAITING_FOR_CUSTOMER
                            || nextStatus == TicketStatus.RESOLVED;

            case WAITING_FOR_CUSTOMER ->
                    nextStatus == TicketStatus.IN_PROGRESS;

            case RESOLVED ->
                    nextStatus == TicketStatus.CLOSED;

            case CLOSED -> false;
        };

        if (!isAllowed) {
            throw new TicketStatusTransitionException(
                    "Invalid status transition from "
                            + currentStatus
                            + " to "
                            + nextStatus
            );
        }
    }

    public TicketCommentResponse addInternalNote(
            UUID authenticatedAgentId,
            UUID ticketId,
            CreateTicketCommentRequest request
    ) {
        Ticket ticket = findTicket(ticketId);

        if (!authenticatedAgentId.equals(ticket.getAssignedAgentId())) {
            throw new TicketAccessDeniedException();
        }

        TicketComment internalNote = new TicketComment(
                ticket,
                authenticatedAgentId,
                request.content().trim(),
                true
        );

        TicketComment savedNote = ticketCommentRepository.save(internalNote);

        return toCommentResponse(savedNote);
    }

    public Page<TicketResponse> getAvailableTickets(
            Pageable pageable
    ) {
        return ticketRepository
                .findByStatusAndAssignedAgentIdIsNull(
                        TicketStatus.OPEN,
                        pageable
                )
                .map(this::toResponse);
    }

    public TicketResponse getTicketDetail(
            UUID authenticatedUserId,
            UUID ticketId
    ) {
        Ticket ticket = findTicket(ticketId);

        ensureTicketParticipant(ticket, authenticatedUserId);

        return toResponse(ticket);
    }
}