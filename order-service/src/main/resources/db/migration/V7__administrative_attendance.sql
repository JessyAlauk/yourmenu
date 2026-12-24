CREATE TABLE tb_administrative_table (
    establishment_id uuid NOT NULL REFERENCES tb_establishment,
    table_number integer NOT NULL CHECK (table_number > 0),
    entry_code uuid NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    active boolean NOT NULL DEFAULT true,
    PRIMARY KEY (establishment_id, table_number)
);
INSERT INTO tb_administrative_table (establishment_id, table_number)
SELECT DISTINCT establishment_id, table_number FROM tb_occupancy WHERE establishment_id IS NOT NULL;

CREATE TABLE tb_table_counter (
    establishment_id uuid PRIMARY KEY REFERENCES tb_establishment,
    last_number integer NOT NULL CHECK (last_number >= 0)
);
INSERT INTO tb_table_counter SELECT establishment_id, max(table_number)
FROM tb_administrative_table GROUP BY establishment_id;

CREATE TABLE tb_customer_identity (
    establishment_id uuid NOT NULL REFERENCES tb_establishment,
    phone varchar(16) NOT NULL CHECK (phone ~ '^[+][1-9][0-9]{1,14}$'),
    date_of_birth date NOT NULL,
    first_name varchar(80),
    last_name varchar(80),
    email varchar(254),
    PRIMARY KEY (establishment_id, phone)
);
ALTER TABLE tb_tab
    ALTER COLUMN occupancy_id DROP NOT NULL,
    ALTER COLUMN table_number DROP NOT NULL,
    ADD COLUMN establishment_id uuid REFERENCES tb_establishment,
    ADD COLUMN identity_phone varchar(16),
    ADD COLUMN cancelled_at timestamptz,
    ADD COLUMN cancellation_reason text,
    ADD CHECK ((occupancy_id IS NULL) = (table_number IS NULL)),
    ADD CHECK ((cancelled_at IS NULL) = (cancellation_reason IS NULL)),
    ADD FOREIGN KEY (establishment_id, identity_phone) REFERENCES tb_customer_identity;
UPDATE tb_tab tab SET establishment_id = occupancy.establishment_id
FROM tb_occupancy occupancy WHERE occupancy.occupancy_id = tab.occupancy_id;

CREATE TABLE tb_customer_arrival (
    tab_id uuid PRIMARY KEY REFERENCES tb_tab,
    establishment_id uuid NOT NULL REFERENCES tb_establishment,
    arrived_at timestamptz NOT NULL
);
