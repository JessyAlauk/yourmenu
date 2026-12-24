package br.com.yourmenu.order.integration;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import javax.sql.DataSource;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import javax.imageio.ImageIO;

import static br.com.yourmenu.order.integration.IntegrationSupport.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PublishedCategorySnapshotIT {
    @Test
    void backfillsOnlyPublishedSelectionsAndIncludesTheParent() throws Exception {
        try (var fixture = new IntegrationSupport("--spring.flyway.target=10")) {
            String parent = category(fixture.administrator(), "Bebidas", null);
            String child = category(fixture.administrator(), "Sucos", parent);
            String hidden = category(fixture.administrator(), "Oculta", null);
            String orphan = category(fixture.administrator(), "Pai excluído da seleção", hidden);
            fixture.jdbc.update("INSERT INTO tb_menu_settings VALUES (?,true,'publicado',null,null,null,null,ARRAY[?::uuid,?::uuid,?::uuid]), (?,false,'rascunho',null,null,null,null,ARRAY[?::uuid])",
                    SCOPE, parent, child, orphan, SCOPE, hidden);
            fixture.jdbc.update("INSERT INTO tb_menu_category(establishment_id,category_id,name) VALUES (?,?::uuid,'Outro')", OTHER, parent);
            fixture.jdbc.update("INSERT INTO tb_menu_settings(establishment_id,published) VALUES (?,true)", OTHER);
            var empty = UUID.randomUUID();
            fixture.jdbc.update("INSERT INTO tb_establishment(establishment_id,slug,public_name,active) VALUES (?,'test-empty','Empty',true)", empty);
            fixture.jdbc.update("INSERT INTO tb_menu_category(establishment_id,name) VALUES (?,'Fora')", empty);
            fixture.jdbc.update("INSERT INTO tb_menu_settings(establishment_id,published,visible_categories) VALUES (?,true,ARRAY[]::uuid[])", empty);
            Flyway.configure().dataSource(fixture.context.getBean(DataSource.class)).load().migrate();
            fixture.new Client().request().get("/menu-settings").then().statusCode(200)
                    .body("description", equalTo("publicado"))
                    .body("categories.categoryId", containsInAnyOrder(parent, child));
            fixture.new Client("test-b").request().get("/menu-settings").then().statusCode(200)
                    .body("categories.name", contains("Outro"));
            fixture.new Client("test-empty").request().get("/menu-settings").then().statusCode(200)
                    .body("categories", empty());
        }
    }

    @Test
    void keepsCategoryMetadataAndOldIconPublicUntilRepublication() throws Exception {
        try (var fixture = new IntegrationSupport()) {
            var admin = fixture.administrator();
            admin.csrf();
            var guest = fixture.new Client();
            String parent = category(admin, "Bebidas", null);
            String child = category(admin, "Sucos", parent);
            String oldIcon = icon(admin, child, 0xffff0000);
            publish(admin, List.of(parent, child));
            guest.request().get("/menu-settings").then().statusCode(200)
                    .body("categories.find { it.name == 'Sucos' }.parentId", equalTo(parent));
            admin.request().body(Map.of("name", "Naturais", "description", "Nova", "symbol", "N", "parentId", parent))
                    .patch("/admin/categories/{id}", child).then().statusCode(200);
            String newIcon = icon(admin, child, 0xff0000ff);
            guest.request().get("/menu-settings").then().statusCode(200)
                    .body("categories.find { it.name == 'Sucos' }.iconId", equalTo(oldIcon));
            guest.request().get("/menu-media/{id}", oldIcon).then().statusCode(200);
            guest.request().get("/menu-media/{id}", newIcon).then().statusCode(404);
            fixture.new Client("test-b").request().get("/menu-media/{id}", oldIcon).then().statusCode(404);
            publish(admin, List.of(parent, child));
            guest.request().get("/menu-settings").then().statusCode(200)
                    .body("categories.find { it.name == 'Naturais' }.description", equalTo("Nova"))
                    .body("categories.find { it.name == 'Naturais' }.iconId", equalTo(newIcon));
            guest.request().get("/menu-media/{id}", oldIcon).then().statusCode(404);
            admin.request().delete("/admin/categories/{id}", child).then().statusCode(204);
            guest.request().get("/menu-settings").then().statusCode(200)
                    .body("categories.categoryId", hasItem(child));
            publish(admin, List.of(parent));
            guest.request().get("/menu-settings").then().statusCode(200)
                    .body("categories.categoryId", contains(parent));
        }
    }

    @Test
    void bootstrapsOnePublishedDefaultForParallelLegacyPostsAndFiltersPhotoWithItem() throws Exception {
        try (var fixture = new IntegrationSupport(); var executor = Executors.newFixedThreadPool(2)) {
            var first = fixture.administrator();
            var second = fixture.administrator();
            first.csrf();
            second.csrf();
            var a = executor.submit(() -> createItem(first, "Suco"));
            var b = executor.submit(() -> createItem(second, "Água"));
            var item = a.get();
            var other = b.get();
            assertEquals(item.get("categoryId"), other.get("categoryId"));
            var guest = fixture.new Client();
            guest.request().get("/menu-settings").then().statusCode(200)
                    .body("categories.categoryId", contains(item.get("categoryId")));
            String photo = upload(first, "/admin/menu-items/" + item.get("menuItemId") + "/photo", 0xff00ff00);
            guest.request().get("/menu-items").then().statusCode(200).body("menuItemId", hasItem(item.get("menuItemId")));
            guest.request().get("/menu-media/{id}", photo).then().statusCode(200);
            publish(first, List.of());
            guest.request().get("/menu-items").then().statusCode(200).body("menuItemId", not(hasItem(item.get("menuItemId"))));
            guest.request().get("/menu-media/{id}", photo).then().statusCode(404);
        }
    }

    private static String category(IntegrationSupport.Client admin, String name, String parent) {
        admin.csrf();
        var body = new java.util.HashMap<>(Map.of("name", name));
        if (parent != null) body.put("parentId", parent);
        return admin.request().body(body).post("/admin/categories").then().statusCode(201).extract().path("categoryId");
    }

    private static void publish(IntegrationSupport.Client admin, List<String> selected) {
        admin.request().body(Map.of("visibleCategories", selected)).put("/admin/menu-settings/draft").then().statusCode(200);
        admin.request().put("/admin/menu-settings/published").then().statusCode(200);
    }

    private static Map<String, ?> createItem(IntegrationSupport.Client admin, String name) {
        return admin.request().body(Map.of("name", name, "alcoholic", false, "available", true, "unitPrice", "12.00"))
                .post("/admin/menu-items").then().statusCode(201).extract().jsonPath().getMap("");
    }

    private static String icon(IntegrationSupport.Client admin, String id, int color) throws Exception {
        return upload(admin, "/admin/categories/" + id + "/icon", color);
    }

    private static String upload(IntegrationSupport.Client admin, String path, int color) throws Exception {
        var image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, color);
        var output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return admin.request().contentType("multipart/form-data").multiPart("file", "icon.png", output.toByteArray(), "image/png")
                .put(path).then().statusCode(200).extract().path("mediaId");
    }
}
