ALTER TABLE tb_establishment ADD COLUMN time_zone text NOT NULL DEFAULT 'America/Sao_Paulo';
CREATE INDEX ix_arrival_reporting ON tb_customer_arrival (establishment_id, arrived_at);
CREATE INDEX ix_external_payment_reporting ON tb_external_payment (paid_at);
CREATE INDEX ix_delivered_item_reporting ON tb_order_item (delivered_at) WHERE delivered_at IS NOT NULL;
