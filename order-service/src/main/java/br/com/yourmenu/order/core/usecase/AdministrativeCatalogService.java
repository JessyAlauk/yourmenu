package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeCatalogStore;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeCatalogStore.Category;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeCatalogStore.Media;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeCatalogStore.Settings;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdministrativeCatalogService {
    private final AdministrativeCatalogStore store;

    public AdministrativeCatalogService(AdministrativeCatalogStore store) {
        this.store = store;
    }

    public List<Category> categories(UUID scope) {
        return store.categories(scope);
    }

    @Transactional
    public Category save(UUID scope, UUID id, String rawName, String description, UUID parent, String symbol) {
        store.lock(scope);
        var prior = id == null ? null : requireCategory(scope, id);
        var name = rawName == null ? "" : rawName.strip();
        if (name.isEmpty() || name.length() > 50 || (description != null && description.length() > 400)
                || (symbol != null && symbol.length() > 20)) throw invalid();
        var existing = store.categories(scope);
        if (existing.stream().anyMatch(c -> !c.categoryId().equals(id) && c.name().equalsIgnoreCase(name))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Categoria já cadastrada");
        }
        if (parent != null && (parent.equals(id) || requireCategory(scope, parent).parentId() != null
                || existing.stream().anyMatch(c -> id != null && id.equals(c.parentId())))) throw invalid();
        var category = new Category(id == null ? UUID.randomUUID() : id, name, description, parent, symbol,
                prior == null || symbol != null ? null : prior.iconId());
        store.save(scope, category);
        return category;
    }

    @Transactional
    public void remove(UUID scope, UUID id) {
        store.lock(scope);
        requireCategory(scope, id);
        if (!store.remove(scope, id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Categoria em uso");
    }

    @Transactional
    public UUID icon(UUID scope, UUID id, byte[] bytes) {
        store.lock(scope);
        var category = requireCategory(scope, id);
        var media = upload(scope, bytes, 2, 1024);
        store.save(scope, new Category(id, category.name(), category.description(), category.parentId(), null, media));
        return media;
    }

    @Transactional
    public UUID photo(UUID scope, UUID id, byte[] bytes) {
        var media = upload(scope, bytes, 5, 2048);
        if (store.setPhoto(scope, id, media) != 1) throw notFound();
        return media;
    }

    public Settings settings(UUID scope, boolean published) {
        return store.settings(scope, published);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PublishedMenu publishedMenu(UUID scope) {
        var settings = store.settings(scope, true);
        var visible = store.publishedCategories(scope);
        return new PublishedMenu(settings.description(), settings.primaryColor(), settings.backgroundColor(),
                settings.logoId(), settings.coverId(), visible.stream().map(Category::categoryId).toList(), visible);
    }

    public record PublishedMenu(String description, String primaryColor, String backgroundColor, UUID logoId,
                                UUID coverId, List<UUID> visibleCategories, List<Category> categories) {}

    @Transactional
    public Settings draft(UUID scope, Settings value) {
        store.lock(scope);
        validateColor(value.primaryColor());
        validateColor(value.backgroundColor());
        if (!store.mediaExists(scope, value.logoId()) || !store.mediaExists(scope, value.coverId())) throw notFound();
        if (value.visibleCategories() != null) value.visibleCategories().forEach(id -> requireCategory(scope, id));
        store.settings(scope, false, value);
        return value;
    }

    @Transactional
    public Settings publish(UUID scope) {
        store.lock(scope);
        var draft = store.settings(scope, false);
        store.settings(scope, true, draft);
        store.replacePublishedCategories(scope);
        return draft;
    }

    @Transactional
    public UUID branding(UUID scope, String kind, byte[] bytes) {
        if (!"logo".equals(kind) && !"cover".equals(kind)) throw notFound();
        store.lock(scope);
        var draft = store.settings(scope, false);
        var id = upload(scope, bytes, 5, 2048);
        store.settings(scope, false, new Settings(draft.description(), draft.primaryColor(), draft.backgroundColor(),
                "logo".equals(kind) ? id : draft.logoId(), "cover".equals(kind) ? id : draft.coverId(), draft.visibleCategories()));
        return id;
    }

    public Media publishedMedia(UUID scope, UUID id) {
        var media = store.publishedMedia(scope, id);
        if (media == null) throw notFound();
        return media;
    }

    private Category requireCategory(UUID scope, UUID id) {
        var category = store.category(scope, id);
        if (category == null) throw notFound();
        return category;
    }

    private UUID upload(UUID scope, byte[] bytes, int megabytes, int edge) {
        if (bytes.length == 0 || bytes.length > megabytes * 1024 * 1024) throw invalid();
        try (var stream = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw invalid();
            var reader = readers.next();
            try {
                reader.setInput(stream);
                var format = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!List.of("png", "jpeg", "webp").contains(format)
                        || reader.getWidth(0) > edge || reader.getHeight(0) > edge || reader.read(0) == null) throw invalid();
                return store.media(scope, "image/" + format, bytes);
            } finally {
                reader.dispose();
            }
        } catch (IOException | IndexOutOfBoundsException invalidImage) {
            throw invalid();
        }
    }

    private static void validateColor(String color) {
        if (color != null && !color.matches("#[0-9a-fA-F]{6}")) throw invalid();
    }

    private static ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dados de catálogo inválidos");
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso não encontrado");
    }
}
