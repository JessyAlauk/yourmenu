ALTER TABLE tb_menu_item ADD COLUMN description text;
ALTER TABLE tb_order_item ADD COLUMN description text;
CREATE TABLE tb_menu_media (
    establishment_id uuid NOT NULL REFERENCES tb_establishment,
    media_id uuid NOT NULL,
    content_type text NOT NULL,
    content bytea NOT NULL,
    PRIMARY KEY (establishment_id, media_id)
);
CREATE TABLE tb_menu_category (
    establishment_id uuid NOT NULL REFERENCES tb_establishment,
    category_id uuid NOT NULL DEFAULT gen_random_uuid(),
    name varchar(50) NOT NULL CHECK (length(trim(name)) > 0),
    description varchar(400),
    parent_id uuid,
    symbol varchar(20),
    icon_id uuid,
    PRIMARY KEY (establishment_id, category_id),
    FOREIGN KEY (establishment_id, parent_id) REFERENCES tb_menu_category,
    FOREIGN KEY (establishment_id, icon_id) REFERENCES tb_menu_media
);
CREATE UNIQUE INDEX uq_menu_category_name ON tb_menu_category (establishment_id, lower(name));
ALTER TABLE tb_menu_item ADD COLUMN category_id uuid, ADD COLUMN photo_id uuid,
    ADD FOREIGN KEY (establishment_id, category_id) REFERENCES tb_menu_category,
    ADD FOREIGN KEY (establishment_id, photo_id) REFERENCES tb_menu_media;

CREATE TABLE tb_menu_settings (
    establishment_id uuid NOT NULL REFERENCES tb_establishment,
    published boolean NOT NULL,
    description text,
    primary_color varchar(7),
    background_color varchar(7),
    logo_id uuid,
    cover_id uuid,
    visible_categories uuid[],
    PRIMARY KEY (establishment_id, published),
    FOREIGN KEY (establishment_id, logo_id) REFERENCES tb_menu_media,
    FOREIGN KEY (establishment_id, cover_id) REFERENCES tb_menu_media
);
WITH seeded AS (
    INSERT INTO tb_menu_category (establishment_id, name)
    SELECT DISTINCT establishment_id, 'Cardápio' FROM tb_menu_item WHERE establishment_id IS NOT NULL
    RETURNING establishment_id, category_id
), updated AS (
    UPDATE tb_menu_item item SET category_id = seeded.category_id
    FROM seeded WHERE seeded.establishment_id = item.establishment_id
)
INSERT INTO tb_menu_settings (establishment_id, published, visible_categories)
SELECT establishment_id, true, ARRAY[category_id] FROM seeded;
