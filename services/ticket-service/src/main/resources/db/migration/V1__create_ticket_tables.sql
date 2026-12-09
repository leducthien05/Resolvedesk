CREATE TABLE tickets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    ticket_number BIGSERIAL NOT NULL UNIQUE,

    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,

    status VARCHAR(30) NOT NULL,
    priority VARCHAR(20) NOT NULL,

    created_by_user_id UUID NOT NULL,
    assigned_agent_id UUID,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_tickets_created_by_user_id
    ON tickets(created_by_user_id);

CREATE INDEX idx_tickets_assigned_agent_id
    ON tickets(assigned_agent_id);

CREATE INDEX idx_tickets_status
    ON tickets(status);

CREATE TABLE ticket_comments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    ticket_id UUID NOT NULL,
    author_user_id UUID NOT NULL,

    content TEXT NOT NULL,
    internal_note BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_ticket_comments_ticket
     FOREIGN KEY (ticket_id)
         REFERENCES tickets(id)
         ON DELETE CASCADE
);

CREATE INDEX idx_ticket_comments_ticket_id
    ON ticket_comments(ticket_id);

CREATE INDEX idx_ticket_comments_author_user_id
    ON ticket_comments(author_user_id);