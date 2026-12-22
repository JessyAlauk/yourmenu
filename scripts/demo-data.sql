BEGIN;

INSERT INTO tb_establishment (establishment_id, slug, public_name, active) VALUES
    ('00000000-0000-4000-8000-000000000101', 'bistro-central', 'Bistrô Central', true),
    ('00000000-0000-4000-8000-000000000102', 'patio-verde', 'Pátio Verde', true)
ON CONFLICT (establishment_id) DO NOTHING;

INSERT INTO tb_staff_account (staff_id, username, password_hash, role, establishment_id, active) VALUES
    ('00000000-0000-4000-8000-000000000201', 'bistro-admin', '{bcrypt}$2a$10$o/lzSrz2njIx8/kU4K7q4OdUBwgC8oQoW6XlucYRzlSzVc.MOYGp.', 'ADMIN', '00000000-0000-4000-8000-000000000101', true),
    ('00000000-0000-4000-8000-000000000202', 'bistro-cozinha', '{bcrypt}$2a$10$o/lzSrz2njIx8/kU4K7q4OdUBwgC8oQoW6XlucYRzlSzVc.MOYGp.', 'KITCHEN', '00000000-0000-4000-8000-000000000101', true),
    ('00000000-0000-4000-8000-000000000203', 'patio-admin', '{bcrypt}$2a$10$o/lzSrz2njIx8/kU4K7q4OdUBwgC8oQoW6XlucYRzlSzVc.MOYGp.', 'ADMIN', '00000000-0000-4000-8000-000000000102', true),
    ('00000000-0000-4000-8000-000000000204', 'patio-cozinha', '{bcrypt}$2a$10$o/lzSrz2njIx8/kU4K7q4OdUBwgC8oQoW6XlucYRzlSzVc.MOYGp.', 'KITCHEN', '00000000-0000-4000-8000-000000000102', true)
ON CONFLICT (staff_id) DO NOTHING;

INSERT INTO tb_menu_item (menu_item_id, name, alcoholic, unit_price, establishment_id, available) VALUES
    ('00000000-0000-4000-8000-000000000301', 'Risoto de cogumelos', false, 38.90, '00000000-0000-4000-8000-000000000101', true),
    ('00000000-0000-4000-8000-000000000302', 'Limonada da casa', false, 8.50, '00000000-0000-4000-8000-000000000101', true),
    ('00000000-0000-4000-8000-000000000303', 'Sanduíche de legumes', false, 26.00, '00000000-0000-4000-8000-000000000102', true),
    ('00000000-0000-4000-8000-000000000304', 'Suco de maracujá', false, 9.00, '00000000-0000-4000-8000-000000000102', true)
ON CONFLICT (menu_item_id) DO NOTHING;

COMMIT;
