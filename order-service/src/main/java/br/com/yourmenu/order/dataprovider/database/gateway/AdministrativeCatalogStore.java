package br.com.yourmenu.order.dataprovider.database.gateway;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AdministrativeCatalogStore {
    private final JdbcClient jdbc;

    public AdministrativeCatalogStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void lock(UUID scope) {
        jdbc.sql("SELECT establishment_id FROM tb_establishment WHERE establishment_id = :scope FOR UPDATE")
                .param("scope", scope).query(UUID.class).single();
    }

    public UUID defaultCategory(UUID scope) {
        return jdbc.sql("SELECT ensure_default_menu_category(:scope)")
                .param("scope", scope).query(UUID.class).single();
    }

    public boolean hasPublication(UUID scope) {
        return jdbc.sql("""
                SELECT EXISTS (SELECT 1 FROM tb_menu_settings WHERE establishment_id = :scope AND published)
                """).param("scope", scope).query(Boolean.class).single();
    }

    public List<Category> publishedCategories(UUID scope) {
        return jdbc.sql("""
                SELECT category_id, name, description, parent_id, symbol, icon_id
                FROM tb_published_menu_category WHERE establishment_id = :scope ORDER BY name, category_id
                """).param("scope", scope).query(Category.class).list();
    }

    public void replacePublishedCategories(UUID scope) {
        jdbc.sql("SELECT replace_published_menu_categories(:scope)")
                .param("scope", scope).query(Integer.class).single();
    }

    public List<Category> categories(UUID scope) {
        return jdbc.sql("""
                SELECT category_id, name, description, parent_id, symbol, icon_id
                FROM tb_menu_category WHERE establishment_id = :scope ORDER BY name, category_id
                """).param("scope", scope).query(Category.class).list();
    }

    public Category category(UUID scope, UUID id) {
        return categories(scope).stream().filter(category -> category.categoryId().equals(id)).findFirst().orElse(null);
    }

    public void save(UUID scope, Category category) {
        jdbc.sql("""
                INSERT INTO tb_menu_category (establishment_id, category_id, name, description, parent_id, symbol, icon_id)
                VALUES (:scope, :id, :name, :description, :parent, :symbol, :icon)
                ON CONFLICT (establishment_id, category_id) DO UPDATE
                SET name = excluded.name, description = excluded.description, parent_id = excluded.parent_id,
                    symbol = excluded.symbol, icon_id = excluded.icon_id
                """).param("scope", scope).param("id", category.categoryId()).param("name", category.name())
                .param("description", category.description()).param("parent", category.parentId())
                .param("symbol", category.symbol()).param("icon", category.iconId()).update();
    }

    public boolean remove(UUID scope, UUID id) {
        return jdbc.sql("""
                DELETE FROM tb_menu_category c WHERE c.establishment_id = :scope AND c.category_id = :id
                    AND NOT EXISTS (SELECT 1 FROM tb_menu_category child
                        WHERE child.establishment_id = :scope AND child.parent_id = :id)
                    AND NOT EXISTS (SELECT 1 FROM tb_menu_item i WHERE i.establishment_id = :scope AND i.category_id = :id)
                    AND NOT EXISTS (SELECT 1 FROM tb_default_menu_category d
                        WHERE d.establishment_id = :scope AND d.category_id = :id)
                """).param("scope", scope).param("id", id).update() == 1;
    }

    public UUID media(UUID scope, String contentType, byte[] content) {
        var id = UUID.randomUUID();
        jdbc.sql("INSERT INTO tb_menu_media VALUES (:scope, :id, :type, :content)")
                .param("scope", scope).param("id", id).param("type", contentType).param("content", content).update();
        return id;
    }

    public int setPhoto(UUID scope, UUID item, UUID media) {
        return jdbc.sql("UPDATE tb_menu_item SET photo_id = :media WHERE establishment_id = :scope AND menu_item_id = :item")
                .param("scope", scope).param("item", item).param("media", media).update();
    }

    public Settings settings(UUID scope, boolean published) {
        return jdbc.sql("""
                SELECT description, primary_color, background_color, logo_id, cover_id, visible_categories
                FROM tb_menu_settings WHERE establishment_id = :scope AND published = :published
                """).param("scope", scope).param("published", published).query((rs, row) -> {
                    var array = rs.getArray("visible_categories");
                    return new Settings(rs.getString("description"), rs.getString("primary_color"),
                            rs.getString("background_color"), rs.getObject("logo_id", UUID.class),
                            rs.getObject("cover_id", UUID.class), array == null ? null : List.of((UUID[]) array.getArray()));
                }).optional().orElse(new Settings(null, null, null, null, null, null));
    }

    public void settings(UUID scope, boolean published, Settings value) {
        jdbc.sql("""
                INSERT INTO tb_menu_settings (establishment_id, published, description, primary_color, background_color,
                    logo_id, cover_id, visible_categories)
                VALUES (:scope, :published, :description, :primary, :background, :logo, :cover, CAST(:visible AS uuid[]))
                ON CONFLICT (establishment_id, published) DO UPDATE SET description = excluded.description,
                    primary_color = excluded.primary_color, background_color = excluded.background_color,
                    logo_id = excluded.logo_id, cover_id = excluded.cover_id, visible_categories = excluded.visible_categories
                """).param("scope", scope).param("published", published).param("description", value.description())
                .param("primary", value.primaryColor()).param("background", value.backgroundColor())
                .param("logo", value.logoId()).param("cover", value.coverId())
                .param("visible", value.visibleCategories() == null ? null : "{" + String.join(",",
                        value.visibleCategories().stream().map(UUID::toString).toList()) + "}").update();
    }

    public boolean mediaExists(UUID scope, UUID id) {
        return id == null || jdbc.sql("SELECT EXISTS (SELECT 1 FROM tb_menu_media WHERE establishment_id = :scope AND media_id = :id)")
                .param("scope", scope).param("id", id).query(Boolean.class).single();
    }

    public Media publishedMedia(UUID scope, UUID id) {
        return jdbc.sql("""
                SELECT m.content_type, m.content FROM tb_menu_media m
                WHERE m.establishment_id = :scope AND m.media_id = :id AND (
                    EXISTS (SELECT 1 FROM tb_menu_settings s WHERE s.establishment_id = :scope AND s.published
                        AND :id IN (s.logo_id, s.cover_id))
                    OR EXISTS (SELECT 1 FROM tb_published_menu_category c
                        WHERE c.establishment_id = :scope AND c.icon_id = :id)
                    OR EXISTS (SELECT 1 FROM tb_menu_item i
                        WHERE i.establishment_id = :scope AND i.available AND i.unit_price IS NOT NULL
                        AND i.photo_id = :id
                        AND (NOT EXISTS (SELECT 1 FROM tb_menu_settings s
                                WHERE s.establishment_id = :scope AND s.published)
                            OR EXISTS (SELECT 1 FROM tb_published_menu_category c
                                WHERE c.establishment_id = :scope AND c.category_id = i.category_id))))
                """).param("scope", scope).param("id", id)
                .query((rs, row) -> new Media(rs.getString(1), rs.getBytes(2))).optional().orElse(null);
    }

    public record Category(UUID categoryId, String name, String description, UUID parentId, String symbol, UUID iconId) {}
    public record Settings(String description, String primaryColor, String backgroundColor, UUID logoId, UUID coverId,
                           List<UUID> visibleCategories) {}
    public record Media(String contentType, byte[] content) {}
}
