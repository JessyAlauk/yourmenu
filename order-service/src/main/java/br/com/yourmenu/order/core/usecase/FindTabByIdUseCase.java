package br.com.yourmenu.order.core.usecase;

import br.com.yourmenu.order.core.domain.TabDomain;
import br.com.yourmenu.order.core.gateway.TabGateway;
import br.com.yourmenu.order.core.exception.OrderException;

import java.util.UUID;

import static br.com.yourmenu.order.core.exception.OrderException.Code.TAB_NOT_FOUND;
import org.springframework.stereotype.Component;

@Component
public class FindTabByIdUseCase {
    private final TabGateway gateway;

    public FindTabByIdUseCase(TabGateway gateway) {
        this.gateway = gateway;
    }

    public TabDomain execute(UUID scope, UUID id) {
        return gateway.findById(scope, id).orElseThrow(() -> new OrderException(TAB_NOT_FOUND, "The tab was not found"));
    }
}
