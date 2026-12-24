package br.com.yourmenu.order.core;

import br.com.yourmenu.order.core.usecase.AdministrativeCatalogService;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeCatalogStore;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeCatalogStore.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdministrativeCatalogServiceTest {
    private final UUID scope = UUID.randomUUID();
    private final UUID root = UUID.randomUUID();
    private final UUID child = UUID.randomUUID();
    private final AdministrativeCatalogStore store = mock(AdministrativeCatalogStore.class);
    private final AdministrativeCatalogService service = new AdministrativeCatalogService(store);

    @Test
    void rejectsInvalidMediaAndHierarchyWithoutReplacingExistingRecords() {
        when(store.category(scope, root)).thenReturn(new Category(root, "Bebidas", null, null, null, UUID.randomUUID()));
        when(store.category(scope, child)).thenReturn(new Category(child, "Sucos", null, root, null, null));
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> service.icon(scope, root, new byte[]{1, 2})).getStatusCode().value());
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> service.save(scope, null, "Nível extra", null, child, null)).getStatusCode().value());
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> service.remove(scope, root)).getStatusCode().value());
        verify(store, never()).save(any(), any());
        verify(store, never()).media(any(), any(), any());
    }

    @Test
    void publishesOnlyAfterExplicitActionAndReportsPublishedSnapshot() {
        var old = new Settings("Anterior", null, null, null, null, List.of(root));
        var draft = new Settings("Atual", null, null, null, null, List.of());
        when(store.mediaExists(scope, null)).thenReturn(true);
        when(store.settings(scope, true)).thenReturn(old, draft);
        when(store.settings(scope, false)).thenReturn(draft);
        service.draft(scope, draft);
        assertEquals(old, service.settings(scope, true));
        verify(store, never()).settings(eq(scope), eq(true), any());
        assertEquals(draft, service.publish(scope));
        var publication = inOrder(store);
        publication.verify(store).settings(scope, true, draft);
        publication.verify(store).replacePublishedCategories(scope);
        assertEquals(draft, service.settings(scope, true));
    }
}
