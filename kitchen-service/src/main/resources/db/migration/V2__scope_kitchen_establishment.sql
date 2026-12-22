ALTER TABLE tb_kitchen_order ADD COLUMN establishment_id uuid;
CREATE INDEX ix_kitchen_order_establishment ON tb_kitchen_order (establishment_id, received_at, order_id);
