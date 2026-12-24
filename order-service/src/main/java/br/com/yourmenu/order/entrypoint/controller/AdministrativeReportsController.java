package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.domain.Establishment;
import br.com.yourmenu.order.core.usecase.AdministrativeReportsService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/establishments/{slug}/admin/reports")
public class AdministrativeReportsController {
    private final AdministrativeReportsService reports;

    public AdministrativeReportsController(AdministrativeReportsService reports) {
        this.reports = reports;
    }

    @GetMapping
    public AdministrativeReportsService.Report report(
            @RequestAttribute Establishment establishment,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reports.report(establishment.establishmentId(), from, to);
    }
}
