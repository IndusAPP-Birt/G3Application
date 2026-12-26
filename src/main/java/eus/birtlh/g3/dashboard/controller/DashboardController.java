package eus.birtlh.g3.dashboard.controller;

import eus.birtlh.g3.common.dto.ApiErrorResponse;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.dashboard.DashboardService;
import eus.birtlh.g3.dashboard.dto.summary.AdminDashboardResponse;
import eus.birtlh.g3.dashboard.dto.incident.IncidentClosureTimeResponse;
import eus.birtlh.g3.dashboard.dto.location.LocationMachinesResponse;
import eus.birtlh.g3.dashboard.dto.incident.MachineIncidentActivityResponse;
import eus.birtlh.g3.dashboard.dto.incident.MonthlyClosedIncidentsResponse;
import eus.birtlh.g3.dashboard.dto.preventive.MonthlyCompletedPreventivesResponse;
import eus.birtlh.g3.dashboard.dto.preventive.MonthlyPreventiveComplianceResponse;
import eus.birtlh.g3.dashboard.dto.work.MyWorkResponse;
import eus.birtlh.g3.dashboard.dto.preventive.PreventiveGenerationForecastResponse;
import eus.birtlh.g3.dashboard.dto.incident.WeeklyIncidentActivityResponse;
import eus.birtlh.g3.dashboard.dto.preventive.WeeklyPreventiveActivityResponse;
import eus.birtlh.g3.dashboard.exception.InvalidDashboardDateRangeException;
import eus.birtlh.g3.user.Role;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Expone los indicadores de mantenimiento, la actividad por máquina y el trabajo asignado a cada usuario.
 */
@Tag(
        name = "Dashboard",
        description = "Consulta de indicadores de mantenimiento, actividad por máquina y trabajo asignado."
)
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Consulta el trabajo pendiente del inspector o del técnico autenticado.
     *
     * @param jwt token validado del que se obtiene el correo electrónico y el rol
     * @return respuesta HTTP 200 con los recuentos del rol autenticado y el otro bloque a nulo
     */
    @Operation(
            summary = "Consulta Mi trabajo",
            description = """
                    "Devuelve al inspector sus preventivos y las incidencias a su cargo.
                    Al técnico de mantenimiento le devuelve las incidencias que tiene asignadas.
                    La identidad y el rol se obtienen del JWT."
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve los recuentos del rol autenticado en inspector o technician.
                                    El otro bloque es nulo y cada recuento puede ser cero.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de inspector o de técnico de mantenimiento.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @GetMapping("/me")
    public ResponseEntity<ApiSuccessResponse<MyWorkResponse>> getMyWork(
            @Parameter(hidden = true)
            @AuthenticationPrincipal @NonNull Jwt jwt
    ) {
        String email = jwt.getSubject();
        Role role = Role.valueOf(jwt.getClaimAsString("role"));
        MyWorkResponse work = dashboardService.getMyWork(email, role);

        return ResponseEntity.ok(
                ApiSuccessResponse.success(work, "Resumen de Mi trabajo obtenido correctamente.")
        );
    }

    /**
     * Consulta los indicadores operativos de mantenimiento.
     *
     * @return respuesta HTTP 200 con los indicadores de atención, los desgloses por estado y gravedad
     * y la carga de trabajo por inspector y técnico
     */
    @Operation(
            summary = "Consulta el resumen de administración",
            description = """
                    Permite al administrador consultar los preventivos sin inspector o vencidos sin completar
                    y las incidencias sin cerrar que carecen de técnico o son de gravedad alta o crítica.
                    Incluye los desgloses de preventivos e incidencias por estado, "
                    el desglose de incidencias sin cerrar por gravedad y la carga de trabajo por inspector y técnico.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    "Devuelve los indicadores de atención, los desgloses por estado y gravedad
                                    y la carga de trabajo por inspector y técnico. Cada recuento puede ser cero
                                    y las listas de carga pueden estar vacías.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @GetMapping("/admin")
    public ResponseEntity<ApiSuccessResponse<AdminDashboardResponse>> getAdminDashboard() {
        AdminDashboardResponse dashboard = dashboardService.getAdminDashboard();

        return ResponseEntity.ok(
                ApiSuccessResponse.success(dashboard, "Resumen de administración obtenido correctamente.")
        );
    }

    /**
     * Consulta las máquinas agrupadas por su ubicación actual.
     *
     * @return respuesta HTTP 200 con las máquinas de cada ubicación y sus totales de preventivos e incidencias
     */
    @Operation(
            summary = "Consulta las máquinas por ubicación",
            description = """ 
                    Disponible para administradores. Incluye todas las máquinas y sus totales históricos
                    de preventivos e incidencias. Las máquinas sin ubicación aparecen al final con location
                    igual a null.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve las máquinas agrupadas por ubicación con sus totales de preventivos
                                    e incidencias.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @GetMapping("/admin/by-location")
    public ResponseEntity<ApiSuccessResponse<List<LocationMachinesResponse>>> getMachinesByLocation() {
        List<LocationMachinesResponse> locations = dashboardService.getMachinesByLocation();

        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        locations,
                        "Máquinas agrupadas por ubicación obtenidas correctamente."
                )
        );
    }

    /**
     * Consulta cuántas incidencias se cerraron en cada uno de los últimos doce meses, incluido el actual.
     *
     * @return respuesta HTTP 200 con doce recuentos en orden cronológico
     */
    @Operation(
            summary = "Consulta las incidencias cerradas por mes",
            description = """ 
                    Permite al administrador consultar los cierres por mes según la fecha de cierre
                    y la zona horaria configurada para la generación de preventivos.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve doce meses consecutivos en orden cronológico, incluido el mes actual.
                                    Los meses sin cierres tienen un recuento de cero.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @GetMapping("/admin/incidents/closed-by-month")
    public ResponseEntity<ApiSuccessResponse<List<MonthlyClosedIncidentsResponse>>> getMonthlyClosedIncidents() {
        List<MonthlyClosedIncidentsResponse> monthlyClosures = dashboardService.getMonthlyClosedIncidents();

        return ResponseEntity.ok(
                ApiSuccessResponse.success(monthlyClosures, "Recuento mensual de incidencias cerradas obtenido correctamente.")
        );
    }

    /**
     * Consulta la actividad de incidencias de la semana laboral actual o de un rango de fechas.
     *
     * @param from fecha inicial inclusiva, opcional si se omiten ambas fechas
     * @param to   fecha final inclusiva, opcional si se omiten ambas fechas
     * @return respuesta HTTP 200 con las fechas del periodo y los recuentos de incidencias comunicadas y cerradas
     * @throws InvalidDashboardDateRangeException si se indica una sola fecha o el rango está invertido
     */
    @Operation(
            summary = "Consulta la actividad semanal de incidencias",
            description = """
                    Consulta las incidencias comunicadas y cerradas en la semana laboral actual,
                    de lunes a viernes, o en el rango inclusivo indicado con from y to.
                    Usa la zona horaria configurada para la generación de preventivos.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve las fechas del periodo, ambas incluidas, y los dos recuentos.
                                    Una incidencia puede contar en ambos si se comunicó y cerró dentro del periodo.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """
                                    Se ha enviado una sola fecha, la fecha inicial es posterior a la final
                                    o alguna fecha tiene un formato inválido.
                                    """,
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @GetMapping("/admin/incidents/weekly-activity")
    public ResponseEntity<ApiSuccessResponse<WeeklyIncidentActivityResponse>> getWeeklyIncidentActivity(
            @Parameter(
                    description = "Fecha inicial incluida, en formato AAAA-MM-DD. Se envía junto con to.",
                    example = "2026-12-14"
            )
            @RequestParam(
                    name = "from",
                    required = false
            )
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @Parameter(
                    description = "Fecha final incluida, en formato AAAA-MM-DD. Se envía junto con from.",
                    example = "2026-12-18"
            )
            @RequestParam(
                    name = "to",
                    required = false
            )
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        WeeklyIncidentActivityResponse activity = dashboardService.getWeeklyIncidentActivity(from, to);

        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        activity,
                        "Actividad semanal de incidencias obtenida correctamente."
                )
        );
    }

    /**
     * Consulta el tiempo mediano entre la comunicación y el cierre de las incidencias cerradas en el periodo.
     *
     * @param from fecha inicial inclusiva, opcional si se omiten ambas fechas
     * @param to   fecha final inclusiva, opcional si se omiten ambas fechas
     * @return respuesta HTTP 200 con las fechas, el número de cierres y la mediana en minutos
     * @throws InvalidDashboardDateRangeException si se indica una sola fecha o el rango está invertido
     */
    @Operation(
            summary = "Consulta el tiempo mediano de cierre de incidencias",
            description = """ 
                    Calcula el tiempo transcurrido entre la comunicación y el cierre de cada incidencia
                    cerrada en el periodo. Usa la semana laboral actual, de lunes a viernes, o el rango
                    inclusivo indicado con from y to, en la zona horaria configurada.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve las fechas del periodo, el número de cierres y la mediana en minutos
                                    redondeada a dos decimales. Si no hubo cierres, la mediana es nula.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """ 
                                    Se ha enviado una sola fecha, la fecha inicial es posterior a la final
                                    o alguna fecha tiene un formato inválido.
                                    """,
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @GetMapping("/admin/incidents/closure-time")
    public ResponseEntity<ApiSuccessResponse<IncidentClosureTimeResponse>> getIncidentClosureTime(
            @Parameter(
                    description = "Fecha inicial incluida, en formato AAAA-MM-DD. Se envía junto con to.",
                    example = "2026-12-14"
            )
            @RequestParam(
                    name = "from",
                    required = false
            )
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @Parameter(
                    description = "Fecha final incluida, en formato AAAA-MM-DD. Se envía junto con from.",
                    example = "2026-12-18"
            )
            @RequestParam(
                    name = "to",
                    required = false
            )
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        // TODO: Valorar un límite para el rango de fechas o calcular la mediana en la base de datos.
        IncidentClosureTimeResponse closureTime = dashboardService.getIncidentClosureTime(from, to);

        return ResponseEntity.ok(
                ApiSuccessResponse.success(closureTime, "Tiempo mediano de cierre obtenido correctamente.")
        );
    }

    /**
     * Consulta las incidencias comunicadas por máquina en el periodo, incluidas las máquinas sin incidencias.
     *
     * @param from fecha inicial inclusiva, opcional si se omiten ambas fechas
     * @param to   fecha final inclusiva, opcional si se omiten ambas fechas
     * @return respuesta HTTP 200 con las fechas del periodo y el recuento por máquina
     * @throws InvalidDashboardDateRangeException si se indica una sola fecha o el rango está invertido
     */
    @Operation(
            summary = "Consulta el recuento de incidencias por máquina",
            description = """
                    Cuenta las incidencias por fecha de comunicación para todas las máquinas del inventario.
                    Usa la semana laboral actual, de lunes a viernes, o el rango inclusivo indicado con from y to,
                    en la zona horaria configurada.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve las fechas del periodo y todas las máquinas, incluidas las que tienen
                                    cero incidencias. Ordena por recuento descendente y, en caso de empate, por ID ascendente.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """ 
                                    Se ha enviado una sola fecha, la fecha inicial es posterior a la final
                                    o alguna fecha tiene un formato inválido.
                                    """,
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @GetMapping("/admin/incidents/by-machine")
    public ResponseEntity<ApiSuccessResponse<MachineIncidentActivityResponse>> getMachineIncidentActivity(
            @Parameter(
                    description = "Fecha inicial incluida, en formato AAAA-MM-DD. Se envía junto con to.",
                    example = "2026-12-14"
            )
            @RequestParam(
                    name = "from",
                    required = false
            )
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @Parameter(
                    description = "Fecha final incluida, en formato AAAA-MM-DD. Se envía junto con from.",
                    example = "2026-12-18"
            )
            @RequestParam(
                    name = "to",
                    required = false
            )
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        MachineIncidentActivityResponse activity = dashboardService.getMachineIncidentActivity(from, to);

        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        activity, "Recuento de incidencias por máquina obtenido correctamente."
                )
        );
    }

    /**
     * Consulta qué asignaciones ya pueden generar su próximo preventivo o podrán hacerlo en los seis días siguientes.
     *
     * @return respuesta HTTP 200 con las fechas de la previsión y las asignaciones agrupadas por elegibilidad
     */
    @Operation(
            summary = "Consulta la previsión de generación de preventivos",
            description = """ 
                    Permite al administrador consultar el próximo vencimiento de cada asignación activa
                    con plan y máquina activos. La primera fecha elegible es el vencimiento menos los días de aviso.
                    La consulta usa la zona horaria configurada para la generación de preventivos.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """ 
                                    Devuelve las fechas del periodo y dos listas. Una contiene las asignaciones
                                    ya elegibles, incluidas las que se vuelven elegibles hoy, y la otra las que se vuelven
                                    elegibles durante los seis días siguientes. Ambas listas pueden estar vacías.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @GetMapping("/admin/preventives/generation-forecast")
    public ResponseEntity<ApiSuccessResponse<PreventiveGenerationForecastResponse>> getPreventiveGenerationForecast() {
        PreventiveGenerationForecastResponse forecast = dashboardService.getPreventiveGenerationForecast();

        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        forecast,
                        "Previsión de generación de preventivos obtenida correctamente."
                )
        );
    }

    /**
     * Consulta cuántos preventivos se completaron en cada uno de los últimos doce meses, incluido el actual.
     *
     * @return respuesta HTTP 200 con doce recuentos en orden cronológico
     */
    @Operation(
            summary = "Consulta los preventivos completados por mes",
            description = """ 
                    Permite al administrador consultar las finalizaciones por mes según la fecha de finalización
                    y la zona horaria configurada para la generación de preventivos.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """ 
                                    Devuelve doce meses consecutivos en orden cronológico, incluido el mes actual.
                                    Los meses sin finalizaciones tienen un recuento de cero.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @GetMapping("/admin/preventives/completed-by-month")
    public ResponseEntity<ApiSuccessResponse<List<MonthlyCompletedPreventivesResponse>>>
    getMonthlyCompletedPreventives() {
        List<MonthlyCompletedPreventivesResponse> monthlyCompletions =
                dashboardService.getMonthlyCompletedPreventives();

        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        monthlyCompletions,
                        "Recuento mensual de preventivos completados obtenido correctamente."
                )
        );
    }

    /**
     * Consulta la actividad de preventivos de la semana laboral actual o de un rango de fechas.
     *
     * @param from fecha inicial inclusiva, opcional si se omiten ambas fechas
     * @param to   fecha final inclusiva, opcional si se omiten ambas fechas
     * @return respuesta HTTP 200 con las fechas del periodo y los recuentos de preventivos generados y completados
     * @throws InvalidDashboardDateRangeException si se indica una sola fecha o el rango está invertido
     */
    @Operation(
            summary = "Consulta la actividad semanal de preventivos",
            description = """ 
                    Consulta los preventivos generados y completados en la semana laboral actual,
                    de lunes a viernes, o en el rango inclusivo indicado con from y to.
                    Usa la zona horaria configurada para la generación de preventivos.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """ 
                                    Devuelve las fechas del periodo, ambas incluidas, y los dos recuentos.
                                    Un preventivo puede contar en ambos si se generó y completó dentro del periodo.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """ 
                                    Se ha enviado una sola fecha, la fecha inicial es posterior a la final
                                    o alguna fecha tiene un formato inválido.
                                    """,
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @GetMapping("/admin/preventives/weekly-activity")
    public ResponseEntity<ApiSuccessResponse<WeeklyPreventiveActivityResponse>> getWeeklyPreventiveActivity(
            @Parameter(
                    description = "Fecha inicial incluida, en formato AAAA-MM-DD. Se envía junto con to.",
                    example = "2026-12-14"
            )
            @RequestParam(
                    name = "from",
                    required = false
            )
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @Parameter(
                    description = "Fecha final incluida, en formato AAAA-MM-DD. Se envía junto con from.",
                    example = "2026-12-18"
            )
            @RequestParam(
                    name = "to",
                    required = false
            )
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        WeeklyPreventiveActivityResponse activity = dashboardService.getWeeklyPreventiveActivity(from, to);

        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        activity,
                        "Actividad semanal de preventivos obtenida correctamente."
                )
        );
    }

    /**
     * Consulta el cumplimiento preventivo por mes de vencimiento, con filtros opcionales por máquina y plan.
     *
     * @param machineId        ID de la máquina que se desea consultar, opcional
     * @param preventivePlanId ID del plan preventivo que se desea consultar, opcional
     * @return respuesta HTTP 200 con doce filas en orden cronológico, con los recuentos y el porcentaje a tiempo
     */
    @Operation(
            summary = "Consulta el cumplimiento preventivo mensual",
            description = """
                    "Permite al administrador consultar los preventivos que vencían en los doce meses anteriores
                    al actual. Puede filtrar por máquina, por plan preventivo o por ambos a la vez.
                    Se considera completado a tiempo el que finalizó el día del vencimiento o antes,
                    según la zona horaria configurada para la generación de preventivos.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    "Devuelve doce filas en orden cronológico. Cada fila incluye el total de vencimientos,
                                    los completados a tiempo, los completados tarde, los vencidos sin completar
                                    y el porcentaje a tiempo. Si los filtros no dejan vencimientos en un mes,
                                    sus recuentos son cero y el porcentaje es nulo."
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Algún ID tiene un formato inválido o es menor o igual a cero.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador.",
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = ApiErrorResponse.class)
                            )
                    )
            }
    )
    @GetMapping("/admin/preventives/compliance-by-month")
    public ResponseEntity<ApiSuccessResponse<List<MonthlyPreventiveComplianceResponse>>> getMonthlyPreventiveCompliance(
            @Parameter(
                    description = "ID de la máquina. Debe ser mayor que cero.",
                    example = "1"
            )
            @RequestParam(
                    name = "machineId",
                    required = false
            )
            @Positive(
                    message = "El ID debe ser mayor que cero."
            )
            Long machineId,

            @Parameter(
                    description = "ID del plan preventivo. Debe ser mayor que cero.",
                    example = "1"
            )
            @RequestParam(
                    name = "preventivePlanId",
                    required = false
            )
            @Positive(
                    message = "El ID debe ser mayor que cero."
            )
            Long preventivePlanId
    ) {
        List<MonthlyPreventiveComplianceResponse> monthlyCompliance =
                dashboardService.getMonthlyPreventiveCompliance(machineId, preventivePlanId);

        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        monthlyCompliance,
                        "Cumplimiento preventivo mensual obtenido correctamente."
                )
        );
    }
}

