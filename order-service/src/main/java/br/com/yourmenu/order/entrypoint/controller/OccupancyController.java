package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.config.SecurityConfiguration;
import br.com.yourmenu.order.core.domain.Establishment;
import br.com.yourmenu.order.core.usecase.OccupancyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.headers.Header;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/establishments/{slug}/occupancies")
public class OccupancyController {
    private final OccupancyService service;
    private final boolean secure;

    public OccupancyController(OccupancyService service, @Value("${server.servlet.session.cookie.secure:false}") boolean secure) {
        this.service = service;
        this.secure = secure;
    }

    @PostMapping
    @Operation(summary = "Abre uma ocupação para a mesa")
    @ApiResponse(responseCode = "201", description = "Ocupação aberta",
            headers = @Header(name = "Location", description = "URI da ocupação criada",
                    schema = @Schema(type = "string")),
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Opened.class)))
    public ResponseEntity<Opened> open(@RequestAttribute Establishment establishment, @RequestBody @Valid OpenRequest input) {
        var occupancy = service.open(establishment.establishmentId(), input.tableNumber());
        var base = "/establishments/" + establishment.slug();
        return ResponseEntity.created(URI.create(base + "/occupancies/" + occupancy.occupancyId()))
                .body(new Opened(occupancy.occupancyId(), occupancy.tableNumber(), occupancy.openedAt(),
                        "/" + establishment.slug() + "/mesa/" + occupancy.occupancyId()));
    }

    @PostMapping("/{id}/customers")
    @Operation(summary = "Cria cadastro temporário, comanda e sessão")
    @ApiResponse(responseCode = "201", description = "Cadastro temporário, comanda e sessão criados",
            headers = {
                @Header(name = "Location", description = "URI da comanda criada", schema = @Schema(type = "string")),
                @Header(name = "Set-Cookie", description = "Emite YOURMENU_CUSTOMER_{slug} e invalida o token CSRF anterior",
                        schema = @Schema(type = "string"))
            },
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Joined.class)))
    public ResponseEntity<Joined> join(@RequestAttribute Establishment establishment, @PathVariable UUID id, @RequestBody @Valid JoinRequest input,
                                       HttpServletRequest request, HttpServletResponse response) {
        var session = service.join(establishment.establishmentId(), id, input.phone(), input.dateOfBirth());
        CookieCsrfTokenRepository.withHttpOnlyFalse().saveToken(null, request, response);
        var cookie = ResponseCookie.from(SecurityConfiguration.customerCookie(establishment), session.sessionId().toString())
                .httpOnly(true).secure(secure).sameSite("Lax").path("/").maxAge(java.time.Duration.ofDays(1)).build();
        return ResponseEntity.created(URI.create("/establishments/" + establishment.slug() + "/tabs/" + session.tabId()))
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new Joined(session.tabId(), session.tabNumber()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta a ocupação e suas comandas")
    public View find(@RequestAttribute Establishment establishment, @PathVariable UUID id) {
        return view(service.find(establishment.establishmentId(), id));
    }

    @PutMapping("/{id}/closure")
    @Operation(summary = "Fecha ocupação e executa a purga na mesma transação")
    public View close(@RequestAttribute Establishment establishment, @PathVariable UUID id) {
        return view(service.close(establishment.establishmentId(), id));
    }

    @GetMapping("/{id}/availability")
    @Operation(summary = "Consulta se a mesa está disponível para ingresso")
    public Availability availability(@RequestAttribute Establishment establishment, @PathVariable UUID id) {
        return new Availability(service.availability(establishment.establishmentId(), id));
    }

    public record Availability(int tableNumber) {}
    public record Opened(UUID occupancyId, int tableNumber, java.time.OffsetDateTime openedAt, String joinUrl) {}

    private View view(OccupancyService.Overview overview) {
        var tabs = overview.tabs().stream().map(tab -> new Tab(tab.tabNumber(), tab.closedTotal() == null
                ? null : tab.closedTotal().toPlainString())).toList();
        return new View(overview.occupancyId(), overview.tableNumber(), overview.openedAt(), overview.closedAt(), tabs);
    }

    public record View(UUID occupancyId, int tableNumber, java.time.OffsetDateTime openedAt,
                       java.time.OffsetDateTime closedAt, java.util.List<Tab> tabs) {}
    public record Tab(long tabNumber, String closedTotal) {}

    public record OpenRequest(@Positive int tableNumber) {}
    public record JoinRequest(@NotBlank String phone, @NotNull LocalDate dateOfBirth) {}
    public record Joined(UUID tabId, long tabNumber) {}
}
