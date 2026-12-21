CREATE TABLE tb_order_outbox (
    event_id uuid PRIMARY KEY,
    order_id uuid NOT NULL REFERENCES tb_order (order_id),
    payload text NOT NULL,
    created_at timestamp with time zone NOT NULL,
    published_at timestamp with time zone,
    next_attempt_at timestamp with time zone NOT NULL,
    attempt_count integer NOT NULL CHECK (attempt_count >= 0),
    claim_token uuid,
    claim_until timestamp with time zone,
    CONSTRAINT uq_order_outbox_order UNIQUE (order_id),
    CONSTRAINT ck_order_outbox_claim CHECK (
        (claim_token IS NULL AND claim_until IS NULL)
        OR (claim_token IS NOT NULL AND claim_until IS NOT NULL)
    )
);

CREATE INDEX ix_order_outbox_pending ON tb_order_outbox (published_at, next_attempt_at, event_id);

CREATE TABLE tb_kitchen_inbox (
    event_id uuid PRIMARY KEY REFERENCES tb_order_outbox (event_id),
    processed_at timestamp with time zone NOT NULL
);
