package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.domain.Establishment;
import br.com.yourmenu.order.core.usecase.AdministrativeAttendanceService;
import br.com.yourmenu.order.core.usecase.AdministrativeAttendanceService.Detail;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeAttendanceStore.Tab;
import br.com.yourmenu.order.dataprovider.database.gateway.AdministrativeAttendanceStore.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/establishments/{slug}/admin")
public class AdministrativeAttendanceController {
    private final AdministrativeAttendanceService attendance;

    public AdministrativeAttendanceController(AdministrativeAttendanceService attendance) {
        this.attendance = attendance;
    }

    @GetMapping("/tables")
    public List<TableResponse> tables(@RequestAttribute Establishment establishment) {
        return responses(establishment, attendance.tables(establishment.establishmentId()));
    }

    @PostMapping("/tables")
    @ResponseStatus(HttpStatus.CREATED)
    public List<TableResponse> createTables(@RequestAttribute Establishment establishment, @Valid @RequestBody Quantity input) {
        return responses(establishment, attendance.createTables(establishment.establishmentId(), input.integerQuantity()));
    }

    @DeleteMapping("/tables/{number}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@RequestAttribute Establishment establishment, @PathVariable int number) {
        attendance.deactivate(establishment.establishmentId(), number);
    }

    @PostMapping("/tabs")
    @ResponseStatus(HttpStatus.CREATED)
    public Tab createTab(@RequestAttribute Establishment establishment, @Valid @RequestBody Customer input) {
        return attendance.createTab(establishment.establishmentId(), input.phone(), input.dateOfBirth(),
                input.firstName(), input.lastName(), input.email());
    }

    @PutMapping("/tables/{number}/tabs/{tabNumber}")
    public Tab link(@RequestAttribute Establishment establishment, @PathVariable int number, @PathVariable long tabNumber) {
        return attendance.link(establishment.establishmentId(), number, tabNumber);
    }

    @GetMapping("/tabs")
    public List<Tab> tabs(@RequestAttribute Establishment establishment, @RequestParam(required = false) Long number,
                          @RequestParam(required = false) String status, @RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "50") int limit) {
        return attendance.tabs(establishment.establishmentId(), number, status, page, limit);
    }

    @GetMapping("/tabs/{number}/detail")
    public Detail detail(@RequestAttribute Establishment establishment, @PathVariable long number) {
        return attendance.detail(establishment.establishmentId(), number);
    }

    @PutMapping("/tabs/{number}/cancellation")
    public Detail cancel(@RequestAttribute Establishment establishment, @PathVariable long number,
                         @Valid @RequestBody Cancellation input) {
        return attendance.cancel(establishment.establishmentId(), number, input.reason());
    }

    private List<TableResponse> responses(Establishment establishment, List<Table> tables) {
        return tables.stream().map(table -> new TableResponse(table.number(), table.available(), table.entryCode(),
                "/" + establishment.slug() + "/mesa/" + table.entryCode(), table.occupancyId())).toList();
    }

    public record TableResponse(int number, boolean available, UUID entryCode, String entryLink, UUID occupancyId) {}
    public record Quantity(@NotNull BigDecimal quantity) {
        public int integerQuantity() {
            try {
                return quantity.intValueExact();
            } catch (ArithmeticException invalid) {
                throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantidade inválida");
            }
        }
    }
    public record Customer(@NotBlank String phone, @NotNull LocalDate dateOfBirth, @Size(max = 80) String firstName,
                           @Size(max = 80) String lastName, @Email @Size(max = 254) String email) {}
    public record Cancellation(@NotBlank @Size(max = 500) String reason) {}
}
