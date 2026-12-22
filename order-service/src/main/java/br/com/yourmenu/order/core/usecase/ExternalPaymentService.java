package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.FinancialTab;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.HistoricalItem;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore.Payment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ExternalPaymentService {
    private final TemporaryServiceStore store;
    private final Clock clock;

    public ExternalPaymentService(TemporaryServiceStore store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Statement find(java.util.UUID scope, long number) {
        return statement(scope, load(scope, number, false));
    }

    @Transactional
    public Statement settle(java.util.UUID scope, long number, String administrator) {
        var tab = load(scope, number, true);
        if (tab.closedAt() == null) {
            throw new OrderException(OrderException.Code.ORDERS_PENDING, "The occupancy remains open");
        }
        if (tab.closedTotal() == null) {
            throw new OrderException(OrderException.Code.TOTAL_UNAVAILABLE, "The legacy total is unavailable");
        }
        if (store.findPayment(scope, tab.tabId()).isEmpty()) {
            store.recordPayment(scope, tab.tabId(), tab.closedTotal(), OffsetDateTime.now(clock), administrator);
        }
        return statement(scope, tab);
    }

    private FinancialTab load(java.util.UUID scope, long number, boolean lock) {
        return store.findFinancialTab(scope, number, lock).orElseThrow(() -> new OrderException(OrderException.Code.TAB_NOT_FOUND, "The tab was not found"));
    }

    private Statement statement(java.util.UUID scope, FinancialTab tab) {
        return new Statement(tab, store.findDeliveredItems(scope, tab.tabId()), store.findPayment(scope, tab.tabId()).orElse(null));
    }

    public record Statement(FinancialTab tab, List<HistoricalItem> items, Payment payment) {}
}
