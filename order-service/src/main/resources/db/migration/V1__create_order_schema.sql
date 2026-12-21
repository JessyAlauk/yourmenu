CREATE TABLE tb_tab (
    tab_id uuid PRIMARY KEY,
    customer_id uuid NOT NULL,
    table_number integer NOT NULL CHECK (table_number > 0),
    created_at timestamp with time zone NOT NULL
);

CREATE TABLE tb_menu_item (
    menu_item_id uuid PRIMARY KEY,
    name varchar(120) NOT NULL,
    alcoholic boolean NOT NULL
);

CREATE TABLE tb_order (
    order_id uuid PRIMARY KEY,
    tab_id uuid NOT NULL REFERENCES tb_tab (tab_id),
    status varchar(24) NOT NULL,
    created_at timestamp with time zone NOT NULL,
    queued_at timestamp with time zone,
    kitchen_received_at timestamp with time zone,
    closed_at timestamp with time zone,
    CONSTRAINT ck_order_status_milestones CHECK (
        (status = 'DRAFT' AND queued_at IS NULL AND kitchen_received_at IS NULL AND closed_at IS NULL)
        OR (status = 'QUEUED' AND queued_at IS NOT NULL AND kitchen_received_at IS NULL AND closed_at IS NULL)
        OR (status = 'IN_KITCHEN' AND queued_at IS NOT NULL AND kitchen_received_at IS NOT NULL AND closed_at IS NULL)
        OR (status = 'CLOSED' AND queued_at IS NOT NULL AND kitchen_received_at IS NOT NULL AND closed_at IS NOT NULL)
    )
);

CREATE INDEX ix_order_tab ON tb_order (tab_id, created_at, order_id);
CREATE INDEX ix_order_kitchen ON tb_order (status, kitchen_received_at, order_id);

CREATE TABLE tb_order_item (
    order_item_id uuid PRIMARY KEY,
    order_id uuid NOT NULL REFERENCES tb_order (order_id),
    menu_item_id uuid NOT NULL REFERENCES tb_menu_item (menu_item_id),
    position integer NOT NULL CHECK (position > 0),
    name varchar(120) NOT NULL,
    alcoholic boolean NOT NULL,
    quantity integer NOT NULL CHECK (quantity > 0),
    status varchar(24) NOT NULL,
    preparing_at timestamp with time zone,
    prepared_at timestamp with time zone,
    delivered_at timestamp with time zone,
    CONSTRAINT uq_order_item_position UNIQUE (order_id, position),
    CONSTRAINT ck_order_item_status_milestones CHECK (
        (status = 'PENDING' AND preparing_at IS NULL AND prepared_at IS NULL AND delivered_at IS NULL)
        OR (status = 'PREPARING' AND preparing_at IS NOT NULL AND prepared_at IS NULL AND delivered_at IS NULL)
        OR (status = 'PREPARED' AND preparing_at IS NOT NULL AND prepared_at IS NOT NULL AND delivered_at IS NULL)
        OR (status = 'DELIVERED' AND preparing_at IS NOT NULL AND prepared_at IS NOT NULL AND delivered_at IS NOT NULL)
    )
);
