DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM tb_order WHERE status IN ('QUEUED', 'IN_KITCHEN')) THEN
        RAISE EXCEPTION 'Deliver all submitted orders before the temporary service migration';
    END IF;
END
$$;

DELETE FROM tb_order_item
WHERE order_id IN (SELECT order_id FROM tb_order WHERE status = 'DRAFT');
DELETE FROM tb_order WHERE status = 'DRAFT';

CREATE TABLE tb_occupancy (
    occupancy_id uuid PRIMARY KEY,
    table_number integer NOT NULL CHECK (table_number > 0),
    opened_at timestamptz NOT NULL,
    closed_at timestamptz,
    CHECK (closed_at >= opened_at)
);

CREATE UNIQUE INDEX uq_occupancy_open_table ON tb_occupancy (table_number) WHERE closed_at IS NULL;

CREATE TABLE tb_temporary_customer (
    customer_id uuid PRIMARY KEY,
    occupancy_id uuid NOT NULL REFERENCES tb_occupancy (occupancy_id),
    phone varchar(16) NOT NULL UNIQUE CHECK (phone ~ '^[+][1-9][0-9]{1,14}$'),
    adult boolean NOT NULL,
    UNIQUE (occupancy_id, customer_id)
);

CREATE TABLE tb_customer_session (
    session_id uuid PRIMARY KEY,
    customer_id uuid NOT NULL REFERENCES tb_temporary_customer (customer_id) ON DELETE CASCADE,
    expires_at timestamptz NOT NULL
);

CREATE SEQUENCE tab_number_seq AS bigint;
ALTER TABLE tb_tab
    ADD COLUMN occupancy_id uuid,
    ADD COLUMN temporary_customer_id uuid UNIQUE,
    ADD COLUMN tab_number bigint NOT NULL DEFAULT nextval('tab_number_seq') UNIQUE,
    ADD COLUMN closed_total numeric(19,2) CHECK (closed_total >= 0);

INSERT INTO tb_occupancy (occupancy_id, table_number, opened_at, closed_at)
SELECT tab.tab_id, tab.table_number, tab.created_at,
       GREATEST(tab.created_at, MAX(orders.closed_at))
FROM tb_tab tab
LEFT JOIN tb_order orders ON orders.tab_id = tab.tab_id
GROUP BY tab.tab_id;

UPDATE tb_tab SET occupancy_id = tab_id;

ALTER TABLE tb_tab
    ALTER COLUMN occupancy_id SET NOT NULL,
    ADD FOREIGN KEY (occupancy_id) REFERENCES tb_occupancy (occupancy_id),
    ADD FOREIGN KEY (occupancy_id, temporary_customer_id)
        REFERENCES tb_temporary_customer (occupancy_id, customer_id)
        ON DELETE SET NULL (temporary_customer_id),
    DROP COLUMN customer_id;

CREATE INDEX ix_tab_occupancy ON tb_tab (occupancy_id);

ALTER TABLE tb_menu_item ADD COLUMN unit_price numeric(19,2) CHECK (unit_price >= 0);
ALTER TABLE tb_order_item ADD COLUMN unit_price numeric(19,2) CHECK (unit_price >= 0);
ALTER TABLE tb_order ADD COLUMN total numeric(19,2) CHECK (total >= 0);

CREATE TABLE tb_staff_account (
    staff_id uuid PRIMARY KEY,
    username varchar(120) NOT NULL UNIQUE,
    password_hash varchar(255) NOT NULL,
    role varchar(16) NOT NULL CHECK (role IN ('KITCHEN', 'ADMIN'))
);

CREATE TABLE tb_external_payment (
    tab_id uuid PRIMARY KEY REFERENCES tb_tab (tab_id),
    amount numeric(19,2) NOT NULL CHECK (amount >= 0),
    paid_at timestamptz NOT NULL,
    staff_id uuid NOT NULL REFERENCES tb_staff_account (staff_id)
);
