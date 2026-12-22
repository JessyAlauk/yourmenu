package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.Establishment;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EstablishmentService {
    private final TemporaryServiceStore store;

    public EstablishmentService(TemporaryServiceStore store) {
        this.store = store;
    }

    public Optional<Establishment> find(String slug) {
        if (slug.length() > 63 || !slug.matches(Establishment.SLUG_PATTERN)) {
            return Optional.empty();
        }
        return store.establishment(slug);
    }
}
