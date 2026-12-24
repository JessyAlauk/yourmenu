CREATE TABLE tb_default_menu_category (
    establishment_id uuid PRIMARY KEY REFERENCES tb_establishment,
    category_id uuid NOT NULL,
    FOREIGN KEY (establishment_id, category_id) REFERENCES tb_menu_category ON DELETE RESTRICT
);

CREATE FUNCTION ensure_default_menu_category(p_scope uuid, p_reuse_legacy boolean DEFAULT false) RETURNS uuid
LANGUAGE plpgsql AS $$
DECLARE
    default_id uuid;
    default_name text := 'Cardápio';
    suffix integer := 2;
BEGIN
    PERFORM 1 FROM tb_establishment WHERE establishment_id = p_scope FOR UPDATE;
    SELECT category_id INTO default_id FROM tb_default_menu_category WHERE establishment_id = p_scope;
    IF FOUND THEN
        RETURN default_id;
    END IF;

    SELECT category_id INTO default_id FROM tb_menu_category
    WHERE p_reuse_legacy AND establishment_id = p_scope AND name = 'Cardápio' AND parent_id IS NULL;
    IF NOT FOUND THEN
        WHILE EXISTS (SELECT 1 FROM tb_menu_category WHERE establishment_id = p_scope
                      AND lower(name) = lower(default_name)) LOOP
            default_name := 'Cardápio ' || suffix;
            suffix := suffix + 1;
        END LOOP;
        INSERT INTO tb_menu_category (establishment_id, name)
        VALUES (p_scope, default_name) RETURNING category_id INTO default_id;
    END IF;
    INSERT INTO tb_default_menu_category VALUES (p_scope, default_id);
    INSERT INTO tb_menu_settings (establishment_id, published, visible_categories)
    VALUES (p_scope, true, ARRAY[default_id]) ON CONFLICT DO NOTHING;

    INSERT INTO tb_menu_settings (establishment_id, published, description, primary_color,
            background_color, logo_id, cover_id, visible_categories)
    SELECT p_scope, false, description, primary_color, background_color, logo_id, cover_id,
        CASE WHEN visible_categories IS NULL OR default_id = ANY(visible_categories)
             THEN visible_categories ELSE array_append(visible_categories, default_id) END
    FROM tb_menu_settings WHERE establishment_id = p_scope AND published
    ON CONFLICT (establishment_id, published) DO UPDATE SET visible_categories =
        CASE WHEN tb_menu_settings.visible_categories IS NULL OR default_id = ANY(tb_menu_settings.visible_categories)
             THEN tb_menu_settings.visible_categories ELSE array_append(tb_menu_settings.visible_categories, default_id) END;
    RETURN default_id;
END;
$$;

DO $$
DECLARE
    scope uuid;
BEGIN
    FOR scope IN SELECT establishment_id FROM tb_establishment ORDER BY establishment_id LOOP
        PERFORM ensure_default_menu_category(scope, true);
        UPDATE tb_menu_item item SET category_id = defaults.category_id
        FROM tb_default_menu_category defaults
        WHERE item.establishment_id = scope AND defaults.establishment_id = scope
            AND item.category_id IS NULL;
    END LOOP;
END;
$$;
