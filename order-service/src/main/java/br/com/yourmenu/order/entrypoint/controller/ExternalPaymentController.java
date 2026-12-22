package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.usecase.ExternalPaymentService;
import br.com.yourmenu.order.core.domain.Establishment;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/establishments/{slug}/admin/tabs/{number}")
public class ExternalPaymentController {
    private final ExternalPaymentService payment;

    public ExternalPaymentController(ExternalPaymentService payment) {
        this.payment = payment;
    }

    @GetMapping
    @Operation(summary = "Consulta comanda permanente e eventual baixa")
    public Statement find(@RequestAttribute Establishment establishment, @PathVariable long number) {
        return represent(payment.find(establishment.establishmentId(), number));
    }

    @PutMapping("/payment")
    @Operation(summary = "Registra baixa integral externa. Repetições retornam a baixa original.")
    public Statement settle(@RequestAttribute Establishment establishment, @PathVariable long number, Authentication staff) {
        return represent(payment.settle(establishment.establishmentId(), number, staff.getName()));
    }
    private Statement represent(ExternalPaymentService.Statement result) {
        var tab = result.tab();
        var history = result.items().stream()
                .map(item -> new Item(item.name(), item.quantity(), money(item.unitPrice())))
                .toList();
        var payment = result.payment();
        return new Statement(new Tab(tab.tabNumber(), tab.tableNumber(), tab.closedAt(), money(tab.closedTotal())),
                history, payment == null ? null : new Payment(money(payment.amount()), payment.paidAt(), payment.administrator()));
    }

    private String money(java.math.BigDecimal amount) {
        return amount == null ? null : amount.toPlainString();
    }

    public record Statement(Tab tab, java.util.List<Item> items, Payment payment) {}
    public record Tab(long tabNumber, int tableNumber, java.time.OffsetDateTime closedAt, String closedTotal) {}
    public record Item(String name, int quantity, String unitPrice) {}
    public record Payment(String amount, java.time.OffsetDateTime paidAt, String administrator) {}
}
