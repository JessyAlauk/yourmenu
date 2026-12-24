CREATE TABLE tb_published_menu_category (
    establishment_id uuid NOT NULL REFERENCES tb_establishment,
    category_id uuid NOT NULL,
    name varchar(50) NOT NULL,
    description varchar(400),
    parent_id uuid,
    symbol varchar(20),
    icon_id uuid,
    PRIMARY KEY (establishment_id, category_id),
    FOREIGN KEY (establishment_id, parent_id) REFERENCES tb_published_menu_category DEFERRABLE INITIALLY DEFERRED,
    FOREIGN KEY (establishment_id, icon_id) REFERENCES tb_menu_media
);

CREATE FUNCTION replace_published_menu_categories(p_scope uuid) RETURNS integer
LANGUAGE plpgsql AS $$
DECLARE
    affected integer;
BEGIN
    DELETE FROM tb_published_menu_category WHERE establishment_id = p_scope;

    INSERT INTO tb_published_menu_category
        (establishment_id, category_id, name, description, parent_id, symbol, icon_id)
    SELECT c.establishment_id, c.category_id, c.name, c.description, c.parent_id, c.symbol, c.icon_id
    FROM tb_menu_category c
    JOIN tb_menu_settings s ON s.establishment_id = c.establishment_id AND s.published
    WHERE c.establishment_id = p_scope
        AND (s.visible_categories IS NULL OR c.category_id = ANY(s.visible_categories))
        AND (c.parent_id IS NULL OR EXISTS (
            SELECT 1 FROM tb_menu_category parent
            WHERE parent.establishment_id = c.establishment_id AND parent.category_id = c.parent_id
                AND parent.parent_id IS NULL
                AND (s.visible_categories IS NULL OR parent.category_id = ANY(s.visible_categories))
        ));

    GET DIAGNOSTICS affected = ROW_COUNT;
    RETURN affected;
END;
$$;

SELECT replace_published_menu_categories(establishment_id) FROM tb_menu_settings WHERE published;
