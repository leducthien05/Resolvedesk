CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    event_type VARCHAR(50) NOT NULL,

    recipient_user_id UUID,
    target_role VARCHAR(20),

    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,

    reference_type VARCHAR(50) NOT NULL,
    reference_id UUID NOT NULL,

    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    read_at TIMESTAMPTZ,

    CONSTRAINT chk_notifications_target
       CHECK (
           recipient_user_id IS NOT NULL
               OR target_role IS NOT NULL
           ),

    CONSTRAINT chk_notifications_read_at
       CHECK (
           (is_read = FALSE AND read_at IS NULL)
               OR is_read = TRUE
           )
);

CREATE INDEX idx_notifications_recipient_created_at
    ON notifications (recipient_user_id, created_at DESC);

CREATE INDEX idx_notifications_target_role_created_at
    ON notifications (target_role, created_at DESC);

CREATE INDEX idx_notifications_reference
    ON notifications (reference_type, reference_id);