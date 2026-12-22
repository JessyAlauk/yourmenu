ALTER TABLE tb_order ADD COLUMN kitchen_revision bigint NOT NULL DEFAULT 0 CHECK (kitchen_revision >= 0);

CREATE TABLE tb_order_kitchen_progress_inbox (
    event_id uuid PRIMARY KEY,
    order_id uuid NOT NULL REFERENCES tb_order (order_id),
    revision bigint NOT NULL CHECK (revision > 0),
    UNIQUE (order_id, revision)
);
