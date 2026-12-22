CREATE TABLE tb_establishment (
    establishment_id uuid PRIMARY KEY,
    slug varchar(63) NOT NULL UNIQUE CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    public_name varchar(120) NOT NULL CHECK (length(trim(public_name)) > 0),
    active boolean NOT NULL DEFAULT true
);

ALTER TABLE tb_occupancy
    ADD COLUMN establishment_id uuid REFERENCES tb_establishment,
    ADD UNIQUE (occupancy_id, establishment_id);
ALTER TABLE tb_menu_item
    ADD COLUMN establishment_id uuid REFERENCES tb_establishment,
    ADD COLUMN available boolean NOT NULL DEFAULT true;
ALTER TABLE tb_staff_account
    ADD COLUMN establishment_id uuid REFERENCES tb_establishment,
    ADD COLUMN active boolean NOT NULL DEFAULT true;
ALTER TABLE tb_temporary_customer
    ADD COLUMN establishment_id uuid REFERENCES tb_establishment,
    DROP CONSTRAINT tb_temporary_customer_phone_key,
    ADD UNIQUE (establishment_id, phone),
    ADD FOREIGN KEY (occupancy_id, establishment_id)
        REFERENCES tb_occupancy (occupancy_id, establishment_id);

DROP INDEX uq_occupancy_open_table;
CREATE UNIQUE INDEX uq_occupancy_open_table ON tb_occupancy (establishment_id, table_number)
    WHERE closed_at IS NULL;
CREATE INDEX ix_occupancy_establishment ON tb_occupancy (establishment_id, occupancy_id);
CREATE INDEX ix_menu_establishment ON tb_menu_item (establishment_id, available, name);
CREATE INDEX ix_customer_establishment ON tb_temporary_customer (establishment_id, occupancy_id);
