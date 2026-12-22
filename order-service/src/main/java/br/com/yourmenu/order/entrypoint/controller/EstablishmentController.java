package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.domain.Establishment;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/establishments/{slug}")
public class EstablishmentController {
    @GetMapping({"", "/"})
    @Operation(summary = "Consulta o nome público de um estabelecimento ativo")
    public PublicEstablishment find(@RequestAttribute Establishment establishment) {
        return new PublicEstablishment(establishment.slug(), establishment.publicName());
    }

    public record PublicEstablishment(String slug, String name) {}
}
