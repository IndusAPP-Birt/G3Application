package eus.birtlh.g3.dashboard.controller;

import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.dashboard.DashboardService;
import eus.birtlh.g3.dashboard.dto.AdminDashboardResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Dashboard", description = "Estadísticas de mantenimiento.")
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "Consulta el resumen de administración")
    @GetMapping("/admin")
    public ResponseEntity<ApiSuccessResponse<AdminDashboardResponse>> getAdminDashboard() {
        AdminDashboardResponse dashboard = dashboardService.getAdminDashboard();

        return ResponseEntity.ok(
                ApiSuccessResponse.success(dashboard, "Resumen de administración obtenido.")
        );
    }
}

