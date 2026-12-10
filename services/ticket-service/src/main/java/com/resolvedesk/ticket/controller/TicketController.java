package com.resolvedesk.ticket.controller;

import com.resolvedesk.ticket.dto.CreateTicketCommentRequest;
import com.resolvedesk.ticket.dto.CreateTicketRequest;
import com.resolvedesk.ticket.dto.TicketCommentResponse;
import com.resolvedesk.ticket.dto.TicketResponse;
import com.resolvedesk.ticket.entity.Ticket;
import com.resolvedesk.ticket.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.UUID;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.resolvedesk.ticket.dto.UpdateTicketStatusRequest;
import org.springframework.web.bind.annotation.PatchMapping;
@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('TICKET_CREATE')")
    public TicketResponse createTicket(
            @AuthenticationPrincipal String userId,
            @Valid @RequestBody CreateTicketRequest request
    ) {
        return ticketService.createTicket(
                UUID.fromString(userId),
                request
        );
    }
    @GetMapping("/my-tickets")
    public Page<TicketResponse> getMyTickets(
            @AuthenticationPrincipal String userId,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ticketService.getMyTickets(
                UUID.fromString(userId),
                pageable
        );
    }

    @GetMapping("/assigned-to-me")
    @PreAuthorize("hasAuthority('TICKET_ASSIGN')")
    public Page<TicketResponse> getAssignedTickets(
            @AuthenticationPrincipal String userId,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ticketService.getAssignedTickets(
                UUID.fromString(userId),
                pageable
        );
    }

    @PatchMapping("/{ticketId}/assign-to-me")
    @PreAuthorize("hasAuthority('TICKET_ASSIGN')")
    public TicketResponse assignTicketToMe(
            @AuthenticationPrincipal String userId,
            @PathVariable UUID ticketId
    ) {
        return ticketService.assignTicketToMe(
                UUID.fromString(userId),
                ticketId
        );
    }

    @PostMapping("/{ticketId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("isAuthenticated()")
    public TicketCommentResponse addComment(
            @AuthenticationPrincipal String userId,
            @PathVariable UUID ticketId,
            @Valid @RequestBody CreateTicketCommentRequest request
    ) {
        return ticketService.addPublicComment(
                UUID.fromString(userId),
                ticketId,
                request
        );
    }

    @GetMapping("/{ticketId}/comments")
    @PreAuthorize("isAuthenticated()")
    public Page<TicketCommentResponse> getComments(
            @AuthenticationPrincipal String userId,
            @PathVariable UUID ticketId,
            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        return ticketService.getTicketComments(
                UUID.fromString(userId),
                ticketId,
                pageable
        );
    }

    @PatchMapping("/{ticketId}/status")
    @PreAuthorize("hasAuthority('TICKET_ASSIGN')")
    public TicketResponse updateTicketStatus(
            @AuthenticationPrincipal String userId,
            @PathVariable UUID ticketId,
            @Valid @RequestBody UpdateTicketStatusRequest request
    ) {
        return ticketService.updateTicketStatus(
                UUID.fromString(userId),
                ticketId,
                request
        );
    }

    @PostMapping("/{ticketId}/internal-notes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('TICKET_REPLY')")
    public TicketCommentResponse addInternalNote(
            @AuthenticationPrincipal String userId,
            @PathVariable UUID ticketId,
            @Valid @RequestBody CreateTicketCommentRequest request
    ) {
        return ticketService.addInternalNote(
                UUID.fromString(userId),
                ticketId,
                request
        );
    }

    @GetMapping("/available")
    @PreAuthorize("hasAuthority('TICKET_ASSIGN')")
    public Page<TicketResponse> getAvailableTickets(
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        return ticketService.getAvailableTickets(pageable);
    }

    @GetMapping("/{ticketId}")
    @PreAuthorize("isAuthenticated()")
    public TicketResponse getTicketDetail(
            @AuthenticationPrincipal String userId,
            @PathVariable UUID ticketId
    ) {
        return ticketService.getTicketDetail(
                UUID.fromString(userId),
                ticketId
        );
    }

}
