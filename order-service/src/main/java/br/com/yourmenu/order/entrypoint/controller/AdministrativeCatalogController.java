package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.domain.Establishment;
import br.com.yourmenu.order.core.usecase.AdministrativeCatalogService;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeCatalogStore.Category;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeCatalogStore.Settings;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/establishments/{slug}")
public class AdministrativeCatalogController {
    private final AdministrativeCatalogService catalog;

    public AdministrativeCatalogController(AdministrativeCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/admin/categories")
    public List<Category> categories(@RequestAttribute Establishment establishment) {
        return catalog.categories(establishment.establishmentId());
    }

    @PostMapping("/admin/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public Category create(@RequestAttribute Establishment establishment, @RequestBody CategoryInput body) {
        return update(establishment, null, body);
    }

    @PatchMapping("/admin/categories/{id}")
    public Category update(@RequestAttribute Establishment establishment, @PathVariable UUID id, @RequestBody CategoryInput body) {
        return catalog.save(establishment.establishmentId(), id, body.name(), body.description(), body.parentId(), body.symbol());
    }

    @DeleteMapping("/admin/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@RequestAttribute Establishment establishment, @PathVariable UUID id) {
        catalog.remove(establishment.establishmentId(), id);
    }

    @PutMapping(value = "/admin/categories/{id}/icon", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MediaId icon(@RequestAttribute Establishment establishment, @PathVariable UUID id,
                        @RequestPart MultipartFile file) throws IOException {
        return new MediaId(catalog.icon(establishment.establishmentId(), id, file.getBytes()));
    }

    @PutMapping(value = "/admin/menu-items/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MediaId photo(@RequestAttribute Establishment establishment, @PathVariable UUID id,
                         @RequestPart MultipartFile file) throws IOException {
        return new MediaId(catalog.photo(establishment.establishmentId(), id, file.getBytes()));
    }

    @GetMapping("/admin/menu-settings/draft")
    public Settings draft(@RequestAttribute Establishment establishment) {
        return catalog.settings(establishment.establishmentId(), false);
    }

    @PutMapping("/admin/menu-settings/draft")
    public Settings draft(@RequestAttribute Establishment establishment, @RequestBody Settings settings) {
        return catalog.draft(establishment.establishmentId(), settings);
    }

    @PutMapping("/admin/menu-settings/published")
    public Settings publish(@RequestAttribute Establishment establishment) {
        return catalog.publish(establishment.establishmentId());
    }

    @GetMapping("/menu-settings")
    public AdministrativeCatalogService.PublishedMenu published(@RequestAttribute Establishment establishment) {
        return catalog.publishedMenu(establishment.establishmentId());
    }

    @PutMapping(value = "/admin/menu-settings/draft/{kind}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MediaId branding(@RequestAttribute Establishment establishment, @PathVariable String kind,
                            @RequestPart MultipartFile file) throws IOException {
        return new MediaId(catalog.branding(establishment.establishmentId(), kind, file.getBytes()));
    }

    @GetMapping("/menu-media/{id}")
    public ResponseEntity<byte[]> media(@RequestAttribute Establishment establishment, @PathVariable UUID id) {
        var media = catalog.publishedMedia(establishment.establishmentId(), id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(media.contentType())).body(media.content());
    }

    public record MediaId(UUID mediaId) {}
    public record CategoryInput(String name, String description, UUID parentId, String symbol) {}
}
