package br.com.yourmenu.order.entrypoint.controller;

import br.com.yourmenu.order.core.domain.Establishment;
import br.com.yourmenu.order.core.domain.MenuItemDomain;
import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.gateway.MenuItemGateway;
import br.com.yourmenu.order.core.usecase.*;
import br.com.yourmenu.order.dataprovider.database.gateway.TemporaryServiceStore;
import br.com.yourmenu.order.entrypoint.controller.dto.mapper.MenuItemMapper;
import br.com.yourmenu.order.entrypoint.controller.handler.GlobalExceptionHandler;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class AdministrativeHttpContractTest {
    private static final String BASE = "/establishments/demo";
    private static final String PRODUCT = """
            {"name":"Suco","alcoholic":false,"unitPrice":"12.00","available":true%s}
            """;
    private final UUID scope = UUID.randomUUID();
    private final Establishment establishment = new Establishment(scope, "demo", "Demo");
    private final AdministrativeAttendanceService attendance = mock(AdministrativeAttendanceService.class);
    private final AdministrativeReportsService reports = mock(AdministrativeReportsService.class);
    private final TemporaryServiceStore occupancyStore = mock(TemporaryServiceStore.class);
    private final OccupancyService occupancy = new OccupancyService(occupancyStore, null, Clock.systemUTC());
    private final MenuItemGateway menu = mock(MenuItemGateway.class);
    private final MockMvc http = standaloneSetup(new AdministrativeAttendanceController(attendance),
            new AdministrativeReportsController(reports), new OccupancyController(occupancy, false),
            new MenuItemController(new FindAllMenuItemsUseCase(menu), new MenuItemMapper()))
            .setControllerAdvice(new GlobalExceptionHandler()).build();

    @Test
    void rejectsFractionalQuantityAndMissingDetail() throws Exception {
        http.perform(post(BASE + "/admin/tables").requestAttr("establishment", establishment)
                        .contentType("application/json").content("{\"quantity\":1.5}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        verifyNoInteractions(attendance);
        when(attendance.detail(scope, 9)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        http.perform(get(BASE + "/admin/tabs/9/detail").requestAttr("establishment", establishment))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void mapsLinkConflictAndReversedInterval() throws Exception {
        when(attendance.link(scope, 1, 9)).thenThrow(new ResponseStatusException(HttpStatus.CONFLICT));
        http.perform(put(BASE + "/admin/tables/1/tabs/9").requestAttr("establishment", establishment))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CONFLICT"));
        when(reports.report(scope, LocalDate.parse("2026-12-23"), LocalDate.parse("2026-12-22")))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST));
        http.perform(get(BASE + "/admin/reports").param("from", "2026-12-23").param("to", "2026-12-22")
                        .requestAttr("establishment", establishment))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void preservesLegacyErrorAndSanitizesUnexpectedFailure() throws Exception {
        http.perform(post(BASE + "/occupancies").requestAttr("establishment", establishment)
                        .contentType("application/json").content("{\"tableNumber\":1}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("TABLE_OCCUPIED"));
        when(attendance.detail(scope, 9)).thenThrow(new IllegalStateException("private detail"));
        http.perform(get(BASE + "/admin/tabs/9/detail").requestAttr("establishment", establishment))
                .andExpect(status().isInternalServerError()).andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"));
    }

    @Test
    void acceptsLegacyProductWithoutCategoryAndRejectsExplicitInvalidCategory() throws Exception {
        var item = UUID.randomUUID();
        var defaultCategory = UUID.randomUUID();
        when(menu.create(eq(scope), any())).thenAnswer(call -> {
            MenuItemDomain input = call.getArgument(1);
            if (input.categoryId() != null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            return new MenuItemDomain(item, input.name(), input.alcoholic(), input.unitPrice(),
                    input.available(), input.description(), defaultCategory, null);
        });
        for (boolean enabled : new boolean[]{false, true}) {
            ReflectionTestUtils.setField(occupancy, "administrativeAttendance", enabled);
            http.perform(post(BASE + "/admin/menu-items").requestAttr("establishment", establishment)
                            .contentType("application/json").content(PRODUCT.formatted("")))
                    .andExpect(status().isCreated()).andExpect(header().string("Location", BASE + "/admin/menu-items/" + item))
                    .andExpect(jsonPath("$.categoryId").value(defaultCategory.toString()));
        }
        http.perform(post(BASE + "/admin/menu-items").requestAttr("establishment", establishment)
                        .contentType("application/json").content(PRODUCT.formatted(",\"categoryId\":\"invalid\"")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        http.perform(post(BASE + "/admin/menu-items").requestAttr("establishment", establishment)
                        .contentType("application/json").content(PRODUCT.formatted(",\"categoryId\":\"" + UUID.randomUUID() + "\"")))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void opensLegacyOccupancyOnlyWhileNewFlowIsInactive() throws Exception {
        when(occupancyStore.open(eq(scope), any(), eq(1), any())).thenReturn(true);
        http.perform(post(BASE + "/occupancies").requestAttr("establishment", establishment)
                        .contentType("application/json").content("{\"tableNumber\":1}"))
                .andExpect(status().isCreated());
        ReflectionTestUtils.setField(occupancy, "administrativeAttendance", true);
        http.perform(post(BASE + "/occupancies").requestAttr("establishment", establishment)
                        .contentType("application/json").content("{\"tableNumber\":1}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("TABLE_LINK_REQUIRED"));
        verify(occupancyStore, times(1)).open(eq(scope), any(), eq(1), any());
    }
}
