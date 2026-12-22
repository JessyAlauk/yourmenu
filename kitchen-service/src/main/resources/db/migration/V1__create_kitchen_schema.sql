CREATE TABLE tb_kitchen_order (
    order_id uuid PRIMARY KEY,
    submission_event_id uuid NOT NULL UNIQUE,
    table_number integer NOT NULL CHECK (table_number > 0),
    received_at timestamptz NOT NULL,
    revision bigint NOT NULL CHECK (revision > 0)
);

CREATE TABLE tb_kitchen_item (
    order_item_id uuid PRIMARY KEY,
    order_id uuid NOT NULL REFERENCES tb_kitchen_order,
    position integer NOT NULL,
    name varchar(120) NOT NULL,
    quantity integer NOT NULL CHECK (quantity > 0),
    status varchar(16) NOT NULL CHECK (status IN ('PENDING','PREPARING','PREPARED','DELIVERED')),
    preparing_at timestamptz,
    prepared_at timestamptz,
    delivered_at timestamptz,
    UNIQUE (order_id, position),
    CHECK ((status = 'PENDING') = (preparing_at IS NULL)),
    CHECK ((status IN ('PENDING','PREPARING')) = (prepared_at IS NULL)),
    CHECK ((status = 'DELIVERED') = (delivered_at IS NOT NULL)),
    CHECK (preparing_at <= prepared_at AND prepared_at <= delivered_at)
);

CREATE TABLE tb_kitchen_outbox (
    event_id uuid PRIMARY KEY,
    order_id uuid NOT NULL REFERENCES tb_kitchen_order,
    revision bigint NOT NULL,
    payload text NOT NULL,
    next_attempt_at timestamptz NOT NULL,
    attempts integer NOT NULL DEFAULT 0,
    claim_token uuid,
    claim_until timestamptz,
    published_at timestamptz,
    UNIQUE (order_id, revision),
    CHECK ((claim_token IS NULL) = (claim_until IS NULL))
);

CREATE INDEX ix_kitchen_outbox_pending ON tb_kitchen_outbox (next_attempt_at) WHERE published_at IS NULL;
