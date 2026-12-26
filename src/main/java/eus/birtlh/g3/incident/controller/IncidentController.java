package eus.birtlh.g3.incident.controller;

import eus.birtlh.g3.common.PaginationConstants;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.incident.IncidentService;
import eus.birtlh.g3.incident.IncidentSeverity;
import eus.birtlh.g3.incident.IncidentStatus;
import eus.birtlh.g3.incident.dto.AssignMaintenanceTechnicianToIncidentRequest;
import eus.birtlh.g3.incident.dto.IncidentActionResponse;
import eus.birtlh.g3.incident.dto.IncidentDetailResponse;
import eus.birtlh.g3.incident.dto.IncidentResponse;
import eus.birtlh.g3.incident.dto.ReassignResponsibleInspectorRequest;
import eus.birtlh.g3.incident.dto.RecordIncidentActionRequest;
import eus.birtlh.g3.incident.dto.RejectIncidentResolutionRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

/**
 * Expone las consultas y las operaciones de gestión de incidencias.
 */
@Tag(
        name = "Incidencias",
        description = """
                Consulta y gestión de incidencias de mantenimiento y búsqueda de sus actuaciones de trabajo
                y rechazos.
                """
)
@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;

    // Catálogos.

    /**
     * Obtiene los niveles de gravedad disponibles para su selección en la API.
     *
     * @return respuesta HTTP 200 con las opciones de catálogo de gravedad
     */
    @Operation(
            summary = "Obtiene los niveles de gravedad de incidencias",
            description = "Devuelve el catálogo de niveles de gravedad disponibles para las incidencias."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la lista de niveles de gravedad con su código y descripción."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = """
                                    La operación requiere el rol de administrador, inspector o técnico
                                    de mantenimiento.
                                    """
                    )
            }
    )
    @GetMapping("/severities")
    public ResponseEntity<ApiSuccessResponse<List<CatalogOptionResponse>>> listAllSeverities() {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getAllSeverities(),
                        "Niveles de gravedad obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene los estados de incidencias disponibles para su selección en la API.
     *
     * @return respuesta HTTP 200 con las opciones de catálogo de estados
     */
    @Operation(
            summary = "Obtiene los estados de incidencias",
            description = "Devuelve el catálogo de estados disponibles para las incidencias."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la lista de estados con su código y descripción."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = """
                                    La operación requiere el rol de administrador, inspector o técnico
                                    de mantenimiento.
                                    """
                    )
            }
    )
    @GetMapping("/statuses")
    public ResponseEntity<ApiSuccessResponse<List<CatalogOptionResponse>>> listAllStatuses() {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getAllStatuses(),
                        "Estados de incidencias obtenidos correctamente."
                )
        );
    }

    // Consultas administrativas.
    // TODO: Validar el desplazamiento (long) page * size en todos los listados paginados
    //  y devolver HTTP 400 si supera Integer.MAX_VALUE.

    /**
     * Obtiene una página de incidencias registradas.
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de incidencias por página
     * @return respuesta HTTP 200 con la página de incidencias
     */
    @Operation(
            summary = "Obtiene incidencias paginadas",
            description = "Devuelve una página de incidencias ordenada por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de incidencias, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador."
                    )
            }
    )
    @GetMapping
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findAllIncidents(
            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE)
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE)
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getAllIncidents(
                                page,
                                size
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de incidencias cuyo código funcional contiene el texto indicado.
     *
     * @param code texto de búsqueda del código funcional
     * @param page Número de página. La primera página es la 0.
     * @param size número de incidencias por página
     * @return respuesta HTTP 200 con una página de incidencias coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Busca incidencias por código funcional",
            description = """
                    Devuelve una página de incidencias cuyo código funcional contiene el texto indicado,
                    sin distinguir entre mayúsculas y minúsculas.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve la página de resultados. Si no hay coincidencias, la página está vacía.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Los parámetros de búsqueda o paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador."
                    )
            }
    )
    @GetMapping("/by-code")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByCode(
            @Parameter(
                    description = "Texto de búsqueda del código funcional.",
                    example = "INC0032"
            )
            @RequestParam("code")
            @NotBlank(message = "El texto de búsqueda del código funcional es obligatorio.")
            @Size(
                    max = 10,
                    message = "El texto de búsqueda del código funcional no puede superar los {max} caracteres."
            )
            String code,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByCode(
                                page,
                                size,
                                code
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de incidencias filtradas por estado.
     *
     * @param status estado por el que se filtran las incidencias
     * @param page   número de página. La primera página es la 0.
     * @param size   número de incidencias por página
     * @return respuesta HTTP 200 con la página de incidencias
     */
    @Operation(
            summary = "Filtra incidencias por estado",
            description = """
                    Devuelve una página de incidencias que se encuentran en el estado indicado.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de incidencias, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El estado o los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador."
                    )
            }
    )
    @GetMapping("/by-status")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByStatus(
            @Parameter(
                    description = "Estado de la incidencia por el que filtrar.",
                    example = "OPEN"
            )
            @RequestParam("status")
            IncidentStatus status,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByStatus(
                                page,
                                size,
                                status
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de incidencias filtradas por gravedad.
     *
     * @param severity nivel de gravedad por el que se filtran las incidencias
     * @param page     número de página. La primera página es la 0.
     * @param size     número de incidencias por página
     * @return respuesta HTTP 200 con la página de incidencias
     */
    @Operation(
            summary = "Filtra incidencias por gravedad",
            description = """
                    Devuelve una página de incidencias con el nivel de gravedad indicado.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de incidencias, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "La gravedad o los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador."
                    )
            }
    )
    @GetMapping("/by-severity")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsBySeverity(
            @Parameter(
                    description = "Nivel de gravedad por el que filtrar.",
                    example = "HIGH"
            )
            @RequestParam("severity")
            IncidentSeverity severity,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsBySeverity(
                                page,
                                size,
                                severity
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Lista de incidencias por ID de máquina.
     *
     * @param machineId ID de la máquina
     * @param page      Número de página. La primera página es la 0.
     * @param size      número de incidencias por página
     * @return respuesta HTTP 200 con una página de incidencias ordenada por ID descendente
     */
    @Operation(
            summary = "Lista incidencias por máquina",
            description = "Disponible para administradores. Ordena los resultados por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de incidencias de la máquina. La página puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """
                                    El ID de la máquina o los parámetros de paginación son inválidos.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador."
                    )
            }
    )
    @GetMapping("/by-machine/{machineId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByMachineId(
            @Parameter(
                    description = "ID de la máquina.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long machineId,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByMachineId(
                                page,
                                size,
                                machineId
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de incidencias asignadas a un técnico concreto.
     *
     * @param page         número de página. La primera página es la 0.
     * @param size         número de incidencias por página
     * @param technicianId ID del técnico asignado a las incidencias
     * @return respuesta HTTP 200 con la página de incidencias
     */
    @Operation(
            summary = "Filtra incidencias por técnico asignado",
            description = """
                    Devuelve una página de incidencias asignadas al técnico de mantenimiento indicado.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de incidencias, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID del técnico o los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador."
                    )
            }
    )
    @GetMapping("/by-technician/{technicianId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByAssignedTechnicianId(
            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @Parameter(
                    description = "ID del técnico de mantenimiento asignado.",
                    example = "10"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long technicianId
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByAssignedTechnicianId(
                                page,
                                size,
                                technicianId
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de incidencias comunicadas por un inspector concreto.
     *
     * @param page        número de página. La primera página es la 0.
     * @param size        número de incidencias por página
     * @param inspectorId ID del inspector que comunicó las incidencias
     * @return respuesta HTTP 200 con la página de incidencias
     */
    @Operation(
            summary = "Filtra incidencias por el inspector que las comunicó",
            description = """
                    Devuelve una página de incidencias comunicadas por el inspector indicado.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de incidencias, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID del inspector o los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador."
                    )
            }
    )
    @GetMapping("/by-reporter/{inspectorId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByReportedByInspectorId(
            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @Parameter(
                    description = "ID del inspector que comunicó las incidencias.",
                    example = "6"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long inspectorId
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByReportedByInspectorId(
                                page,
                                size,
                                inspectorId
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    // Incidencias asignadas al técnico.

    /**
     * Obtiene una página de incidencias asignadas al técnico autenticado.
     *
     * @param page Número de página. La primera página es la 0.
     * @param size número de incidencias por página
     * @param jwt  token cuyo sujeto identifica al técnico autenticado
     * @return respuesta HTTP 200 con una página de incidencias asignadas, que puede estar vacía
     */
    @Operation(
            summary = "Obtiene las incidencias asignadas al técnico autenticado",
            description = """
                    Devuelve las incidencias asignadas al técnico autenticado.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de incidencias asignadas, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de técnico de mantenimiento."
                    )
            }
    )
    @GetMapping("/me")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByAssignedTechnicianEmail(
            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByAssignedTechnicianEmail(
                                page,
                                size,
                                jwt.getSubject(),
                                null
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Busca incidencias asignadas al técnico autenticado por código funcional.
     *
     * @param code texto de búsqueda del código funcional
     * @param page Número de página. La primera página es la 0.
     * @param size número de incidencias por página
     * @param jwt  token cuyo sujeto identifica al técnico autenticado
     * @return respuesta HTTP 200 con una página de incidencias coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Busca incidencias asignadas al técnico autenticado por código funcional",
            description = """
                    Devuelve incidencias asignadas al técnico autenticado.
                    Busca por coincidencia parcial del código funcional sin distinguir entre mayúsculas y minúsculas.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve la página de resultados. Si no hay coincidencias, la página está vacía.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Los parámetros de búsqueda o paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de técnico de mantenimiento."
                    )
            }
    )
    @GetMapping("/me/by-code")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findMyAssignedIncidentsByCode(
            @Parameter(
                    description = """
                            Texto de búsqueda del código funcional. Debe contener entre 1 y 10 caracteres y no
                            estar en blanco.
                            """,
                    example = "INC00"
            )
            @RequestParam("code")
            @NotBlank(message = "El texto de búsqueda del código funcional es obligatorio.")
            @Size(
                    max = 10,
                    message = "El texto de búsqueda del código funcional no puede superar los {max} caracteres."
            )
            String code,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByAssignedTechnicianEmail(
                                page,
                                size,
                                jwt.getSubject(),
                                code
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Filtra incidencias asignadas al técnico autenticado por estado.
     *
     * @param status estado por el que filtrar
     * @param page   Número de página. La primera página es la 0.
     * @param size   número de incidencias por página
     * @param jwt    token cuyo sujeto identifica al técnico autenticado
     * @return respuesta HTTP 200 con una página de incidencias coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Filtra incidencias asignadas al técnico autenticado por estado",
            description = """
                    Devuelve incidencias asignadas al técnico autenticado.
                    Incluye solo los registros en el estado indicado.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve la página de resultados. Si no hay coincidencias, la página está vacía.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El estado indicado o los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de técnico de mantenimiento."
                    )
            }
    )
    @GetMapping("/me/by-status")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findMyAssignedIncidentsByStatus(
            @Parameter(
                    description = "Estado por el que se filtran las incidencias.",
                    example = "IN_PROGRESS"
            )
            @RequestParam("status") IncidentStatus status,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getAssignedIncidentsByStatus(
                                page,
                                size,
                                jwt.getSubject(),
                                status
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Filtra por gravedad las incidencias asignadas al técnico autenticado.
     *
     * @param severity nivel de gravedad por el que filtrar
     * @param page     Número de página. La primera página es la 0.
     * @param size     número de incidencias por página
     * @param jwt      token cuyo sujeto identifica al técnico autenticado
     * @return respuesta HTTP 200 con una página de incidencias coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Filtra mis incidencias asignadas por gravedad",
            description = """
                    Devuelve las incidencias asignadas al técnico de mantenimiento autenticado con el nivel
                    de gravedad indicado.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de incidencias, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """
                                    Falta indicar la gravedad, su valor no es válido o los parámetros de paginación
                                    no son válidos.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de técnico de mantenimiento."
                    )
            }
    )
    @GetMapping("/me/by-severity")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findMyAssignedIncidentsBySeverity(
            @Parameter(
                    description = "Nivel de gravedad por el que filtrar.",
                    example = "HIGH"
            )
            @RequestParam("severity")
            IncidentSeverity severity,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getAssignedIncidentsBySeverity(
                                page,
                                size,
                                jwt.getSubject(),
                                severity
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    // Incidencias comunicadas por el inspector.

    /**
     * Obtiene una página de incidencias comunicadas por el inspector autenticado.
     *
     * @param page Número de página. La primera página es la 0.
     * @param size número de incidencias por página
     * @param jwt  token JWT del inspector autenticado
     * @return respuesta HTTP 200 con una página de incidencias comunicadas, que puede estar vacía
     */
    @Operation(
            summary = "Obtiene las incidencias comunicadas por el inspector autenticado",
            description = """
                    Devuelve una página de incidencias comunicadas por el inspector autenticado,
                    incluidas las transferidas a otro responsable.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de incidencias, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de inspector."
                    )
            }
    )
    @GetMapping("/reported-by-me")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByReportedByInspectorEmail(
            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByReportedByInspectorEmail(
                                page,
                                size,
                                jwt.getSubject(),
                                null
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Busca incidencias comunicadas por el inspector autenticado por código funcional.
     *
     * @param code texto de búsqueda del código funcional
     * @param page Número de página. La primera página es la 0.
     * @param size número de incidencias por página
     * @param jwt  token cuyo sujeto identifica al inspector autenticado
     * @return respuesta HTTP 200 con una página de incidencias coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Busca incidencias comunicadas por el inspector autenticado por código funcional",
            description = """
                    Devuelve incidencias comunicadas por el inspector autenticado, incluidas las transferidas
                    a otro responsable.
                    Busca por coincidencia parcial del código funcional sin distinguir entre mayúsculas y minúsculas.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve la página de resultados. Si no hay coincidencias, la página está vacía.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Los parámetros de búsqueda o paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de inspector."
                    )
            }
    )
    @GetMapping("/reported-by-me/by-code")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findMyReportedIncidentsByCode(
            @Parameter(
                    description = """
                            Texto de búsqueda del código funcional. Debe contener entre 1 y 10 caracteres y
                            no estar en blanco.
                            """,
                    example = "INC00"
            )
            @RequestParam("code")
            @NotBlank(message = "El texto de búsqueda del código funcional es obligatorio.")
            @Size(
                    max = 10,
                    message = "El texto de búsqueda del código funcional no puede superar los {max} caracteres."
            )
            String code,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByReportedByInspectorEmail(
                                page,
                                size,
                                jwt.getSubject(),
                                code
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Filtra incidencias comunicadas por el inspector autenticado por estado.
     *
     * @param status estado por el que filtrar
     * @param page   Número de página. La primera página es la 0.
     * @param size   número de incidencias por página
     * @param jwt    token cuyo sujeto identifica al inspector autenticado
     * @return respuesta HTTP 200 con una página de incidencias coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Filtra incidencias comunicadas por el inspector autenticado por estado",
            description = """
                    Devuelve incidencias comunicadas por el inspector autenticado, incluidas las transferidas
                    a otro responsable.
                    Incluye solo los registros en el estado indicado.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la página de resultados. Si no hay coincidencias, la página está vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El estado indicado o los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de inspector."
                    )
            }
    )
    @GetMapping("/reported-by-me/by-status")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findMyReportedIncidentsByStatus(
            @Parameter(
                    description = "Estado por el que se filtran las incidencias.",
                    example = "CLOSED"
            )
            @RequestParam("status")
            IncidentStatus status,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getReportedIncidentsByStatus(
                                page,
                                size,
                                jwt.getSubject(),
                                status
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Filtra por gravedad las incidencias que comunicó el inspector autenticado.
     *
     * @param severity nivel de gravedad por el que filtrar
     * @param page     Número de página. La primera página es la 0.
     * @param size     número de incidencias por página
     * @param jwt      token cuyo sujeto identifica al inspector autenticado
     * @return respuesta HTTP 200 con una página de incidencias coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Filtra las incidencias que comuniqué por gravedad",
            description = """
                    Devuelve las incidencias que comunicó el inspector autenticado con el nivel de gravedad indicado,
                    incluidas las transferidas a otro responsable.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de incidencias, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """
                                    Falta indicar la gravedad, su valor no es válido o los parámetros de paginación
                                    no son válidos.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de inspector."
                    )
            }
    )
    @GetMapping("/reported-by-me/by-severity")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findMyReportedIncidentsBySeverity(
            @Parameter(
                    description = "Nivel de gravedad por el que filtrar.",
                    example = "HIGH"
            )
            @RequestParam("severity")
            IncidentSeverity severity,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getReportedIncidentsBySeverity(
                                page,
                                size,
                                jwt.getSubject(),
                                severity
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    // Incidencias a cargo del inspector.

    /**
     * Obtiene una página de incidencias a cargo del inspector autenticado.
     *
     * @param page Número de página. La primera página es la 0.
     * @param size número de incidencias por página
     * @param jwt  JWT del inspector autenticado
     * @return respuesta HTTP 200 con una página de incidencias a cargo del inspector, que puede estar vacía
     */
    @Operation(
            summary = "Obtiene las incidencias a cargo del inspector autenticado",
            description = """
                    Devuelve una página de incidencias a cargo del inspector autenticado.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de incidencias a cargo del inspector, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de inspector."
                    )
            }
    )
    @GetMapping("/managed-by-me")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByResponsibleInspectorEmail(
            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByResponsibleInspectorEmail(
                                page,
                                size,
                                jwt.getSubject()
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Busca incidencias a cargo del inspector autenticado por código funcional.
     *
     * @param code texto de búsqueda del código funcional
     * @param page Número de página. La primera página es la 0.
     * @param size número de incidencias por página
     * @param jwt  token cuyo sujeto identifica al inspector autenticado
     * @return respuesta HTTP 200 con una página de incidencias coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Busca incidencias a cargo del inspector autenticado por código funcional",
            description = """
                    Devuelve incidencias a cargo del inspector autenticado.
                    Busca por coincidencia parcial del código funcional sin distinguir entre mayúsculas y minúsculas.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la página de resultados. Si no hay coincidencias, la página está vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Los parámetros de búsqueda o paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de inspector."
                    )
            }
    )
    @GetMapping("/managed-by-me/by-code")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findMyManagedIncidentsByCode(
            @Parameter(
                    description = "Texto de búsqueda del código funcional. Debe contener entre 1 y 10 caracteres y no estar en blanco.",
                    example = "INC0032"
            )
            @RequestParam("code")
            @NotBlank(message = "El texto de búsqueda del código funcional es obligatorio.")
            @Size(
                    max = 10,
                    message = "El texto de búsqueda del código funcional no puede superar los {max} caracteres."
            )
            String code,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getManagedIncidentsByCode(
                                page, size, jwt.getSubject(), code
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Filtra incidencias a cargo del inspector autenticado por estado.
     *
     * @param status estado por el que filtrar
     * @param page   Número de página. La primera página es la 0.
     * @param size   número de incidencias por página
     * @param jwt    token cuyo sujeto identifica al inspector autenticado
     * @return respuesta HTTP 200 con una página de incidencias coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Filtra incidencias a cargo del inspector autenticado por estado",
            description = """
                    Devuelve incidencias a cargo del inspector autenticado.
                    Incluye solo los registros en el estado indicado.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la página de resultados. Si no hay coincidencias, la página está vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El estado indicado o los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de inspector."
                    )
            }
    )
    @GetMapping("/managed-by-me/by-status")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findMyManagedIncidentsByStatus(
            @Parameter(
                    description = "Estado por el que se filtran las incidencias.",
                    example = "RESOLVED"
            )
            @RequestParam("status") IncidentStatus status,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getManagedIncidentsByStatus(
                                page,
                                size,
                                jwt.getSubject(),
                                status
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Filtra por gravedad las incidencias a cargo del inspector autenticado.
     *
     * @param severity nivel de gravedad por el que filtrar
     * @param page     Número de página. La primera página es la 0.
     * @param size     número de incidencias por página
     * @param jwt      token cuyo sujeto identifica al inspector autenticado
     * @return respuesta HTTP 200 con una página de incidencias coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Filtra las incidencias a mi cargo por gravedad",
            description = """
                    Devuelve las incidencias de las que es responsable el inspector autenticado con el
                    nivel de gravedad indicado.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de incidencias, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """
                                    Falta indicar la gravedad, su valor no es válido o los parámetros de paginación
                                    no son válidos.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de inspector."
                    )
            })
    @GetMapping("/managed-by-me/by-severity")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findMyManagedIncidentsBySeverity(
            @Parameter(
                    description = "Nivel de gravedad por el que filtrar.",
                    example = "HIGH"
            )
            @RequestParam("severity")
            IncidentSeverity severity,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de incidencias por página.",
                    example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getManagedIncidentsBySeverity(
                                page,
                                size,
                                jwt.getSubject(),
                                severity
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    // Detalle e historial.

    /**
     * Obtiene el detalle de una incidencia por su ID.
     *
     * <p>La respuesta incluye las actuaciones de trabajo y los rechazos en orden cronológico. Puede
     * consultarla administración, el inspector que la comunicó, el responsable vigente o el
     * técnico asignado.</p>
     *
     * @param id  ID de la incidencia solicitada
     * @param jwt token JWT del usuario autenticado
     * @return respuesta HTTP 200 con el detalle de la incidencia
     */
    @Operation(
            summary = "Obtiene el detalle de una incidencia por ID",
            description = """
                    Consulta una incidencia por su ID.
                    Pueden consultarla administración, el inspector que la comunicó, el responsable vigente
                    y el técnico asignado.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve el detalle con las actuaciones de trabajo y los rechazos en
                                    orden cronológico.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID no es válido. Debe ser un número entero. El ID debe ser mayor que cero."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "El usuario autenticado no puede consultar esta incidencia."
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe la incidencia indicada o el usuario autenticado."
                    )
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<IncidentDetailResponse>> findIncidentById(
            @Parameter(
                    description = "ID de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentById(
                                id,
                                jwt.getSubject()
                        ),
                        "Incidencia obtenida correctamente."
                )
        );
    }

    /**
     * Obtiene una actuación de trabajo o un rechazo por su ID con los permisos
     * de lectura de la incidencia.
     *
     * @param id       ID de la incidencia
     * @param actionId ID de la actuación dentro de la incidencia
     * @param jwt      token JWT del usuario autenticado
     * @return respuesta HTTP 200 con la actuación solicitada
     */
    @Operation(
            summary = "Obtiene una actuación por ID",
            description = """
                    Consulta una actuación de trabajo o un rechazo de la incidencia indicada.
                    Disponible para administración, el inspector que comunicó la incidencia, el responsable
                    vigente y el técnico asignado.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la entrada solicitada con su tipo, autor y fecha de registro."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Los ID de la incidencia y de la actuación deben ser números enteros mayores que cero."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "El usuario autenticado no puede consultar esta incidencia."
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe la incidencia, la actuación en esa incidencia o el usuario autenticado."
                    )
            }
    )
    @GetMapping("/{id}/actions/{actionId}")
    public ResponseEntity<ApiSuccessResponse<IncidentActionResponse>> findIncidentActionById(
            @Parameter(
                    description = "ID de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Parameter(
                    description = "ID de la actuación.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long actionId,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentActionById(
                                id,
                                actionId,
                                jwt.getSubject()
                        ),
                        "Actuación obtenida correctamente."
                )
        );
    }

    /**
     * Busca actuaciones de trabajo y rechazos por coincidencia parcial del código funcional.
     *
     * @param code texto de búsqueda del código funcional
     * @param page Número de página. La primera página es la 0.
     * @param size número de resultados por página
     * @param jwt  token cuyo sujeto identifica al usuario autenticado
     * @return respuesta HTTP 200 con una página de coincidencias accesibles, que puede estar vacía
     */
    @Operation(
            summary = "Busca actuaciones y rechazos por código funcional",
            description = """
                    Busca por código funcional completo o parcial, sin distinguir entre mayúsculas y minúsculas.
                    El administrador puede consultar todas las incidencias. El inspector puede consultar
                    las que comunicó o tiene a su cargo. El técnico puede consultar las que tiene asignadas.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve una página de actuaciones de trabajo y rechazos accesibles.
                                    Si no hay coincidencias, la página está vacía.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Los parámetros de búsqueda o paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = """
                                    La operación requiere el rol de administrador, inspector o técnico
                                    de mantenimiento.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe el usuario identificado por el JWT."
                    )
            }
    )
    @GetMapping("/actions/by-code")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentActionResponse>>> findIncidentActionsByCode(
            @Parameter(
                    description = "Código funcional completo o parcial de una actuación de trabajo o un rechazo.",
                    example = "ACT"
            )
            @RequestParam("code")
            @NotBlank(message = "El texto de búsqueda del código funcional es obligatorio.")
            @Size(
                    max = 10,
                    message = "El texto de búsqueda del código funcional no puede superar los {max} caracteres."
            )
            String code,

            @Parameter(
                    description = "Número de página. La primera página es la 0.",
                    example = "0"
            )
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

            @Parameter(
                    description = "Número de resultados por página.", example = "20"
            )
            @RequestParam(
                    name = "size",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE_SIZE,
                    message = "El tamaño de página debe ser {value} o mayor."
            )
            @Max(
                    value = PaginationConstants.MAX_PAGE_SIZE,
                    message = "El tamaño de página no puede superar {value}."
            )
            int size,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentActionsByCode(
                                page,
                                size,
                                code,
                                jwt.getSubject()
                        ),
                        "Actuaciones obtenidas correctamente."
                )
        );
    }

    // Ciclo de vida de la incidencia.

    /**
     * Asigna un técnico de mantenimiento a una incidencia abierta o cambia el técnico de una
     * incidencia asignada o en curso.
     *
     * @param id      ID de la incidencia que se asigna
     * @param request solicitud con el ID del técnico de mantenimiento
     * @param jwt     token JWT del inspector autenticado
     * @return respuesta HTTP 200 con la incidencia actualizada
     */
    @Operation(
            summary = "Asigna o reasigna el técnico de una incidencia",
            description = """
                    El inspector responsable puede asignar un técnico habilitado en OPEN
                    o cambiarlo en ASSIGNED o IN_PROGRESS. La reasignación conserva el estado,
                    la fecha de inicio, las actuaciones y sus autores.
                    Repetir la petición con el mismo técnico habilitado conserva las fechas y evita avisos duplicados.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la incidencia con el técnico asignado vigente."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """
                                    El ID o el cuerpo de la solicitud no son válidos, o el usuario indicado
                                    no es un técnico de mantenimiento habilitado.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = """
                                    La operación requiere que el inspector autenticado sea el responsable
                                    de la incidencia.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe la incidencia, el técnico o el inspector autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "La incidencia está resuelta o cerrada."
                    )
            }
    )
    @PutMapping("/{id}/assignment")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> assignMaintenanceTechnicianToIncident(
            @Parameter(
                    description = "ID de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody
            AssignMaintenanceTechnicianToIncidentRequest request,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.assignMaintenanceTechnicianToIncident(
                                id,
                                request,
                                jwt.getSubject()
                        ),
                        "Técnico de mantenimiento asignado correctamente."
                )
        );
    }

    /**
     * Cambia el inspector responsable de una incidencia que todavía no está cerrada.
     *
     * @param id      ID de la incidencia
     * @param request solicitud con el ID del nuevo inspector responsable
     * @param jwt     token JWT del administrador autenticado
     * @return respuesta HTTP 200 con la incidencia y su inspector responsable vigente
     */
    @Operation(
            summary = "Cambia el inspector responsable de una incidencia",
            description = """
                    Un administrador puede transferir la gestión a un inspector habilitado.
                    La incidencia conserva al inspector que la comunicó.
                    Solicitar el inspector vigente conserva la asignación y evita otro aviso.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la incidencia con el inspector responsable vigente."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """
                                    El ID o el cuerpo de la solicitud no son válidos, o el usuario indicado no
                                    es un inspector habilitado.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de administrador."
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe la incidencia, el inspector o el administrador autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "La incidencia está cerrada."
                    )
            }
    )
    @PutMapping("/{id}/responsible-inspector")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> reassignResponsibleInspector(
            @Parameter(
                    description = "ID de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody @NonNull
            ReassignResponsibleInspectorRequest request,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.reassignResponsibleInspector(
                                id,
                                request.inspectorId(),
                                jwt.getSubject()
                        ),
                        "Inspector responsable actualizado correctamente."
                )
        );
    }

    /**
     * Inicia la reparación de una incidencia asignada.
     *
     * @param id  ID de la incidencia que se inicia
     * @param jwt token JWT del técnico de mantenimiento autenticado
     * @return respuesta HTTP 200 con la incidencia iniciada
     */
    @Operation(
            summary = "Inicia una incidencia asignada",
            description = "Inicia la reparación de una incidencia asignada al técnico de mantenimiento autenticado."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la incidencia en progreso con su fecha de inicio."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """
                                    El ID no es válido. Debe ser un número entero. El ID debe ser mayor que cero.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = """
                                    La operación requiere el rol de técnico de mantenimiento y que la incidencia
                                    esté asignada al técnico autenticado.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe la incidencia o el técnico autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "La incidencia no está en estado asignado."
                    )
            }
    )
    @PutMapping("/{id}/start")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> startIncident(
            @Parameter(
                    description = "ID de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.startIncident(
                                id,
                                jwt.getSubject()
                        ),
                        "Incidencia iniciada correctamente."
                )
        );
    }

    /**
     * Registra una actuación realizada durante la reparación de una incidencia.
     *
     * @param id      ID de la incidencia sobre la que se registra el trabajo
     * @param request solicitud con la descripción del trabajo realizado
     * @param jwt     token JWT del técnico de mantenimiento autenticado
     * @return respuesta HTTP 201 con la actuación creada y su URL en la cabecera {@code Location}
     */
    @Operation(
            summary = "Registra una actuación en una incidencia",
            description = """
                    Registra el trabajo del técnico asignado en una incidencia en progreso. Devuelve la
                    actuación con su código funcional ACT y la URL de consulta por ID en la cabecera Location.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Devuelve la actuación registrada.",
                            headers = @Header(
                                    name = "Location",
                                    description = "URL de consulta de la actuación creada dentro de su incidencia.",
                                    schema = @Schema(
                                            type = "string",
                                            format = "uri"
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID o el cuerpo de la solicitud no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = """
                                    La operación requiere el rol de técnico de mantenimiento y que la incidencia
                                    esté asignada al técnico autenticado.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe la incidencia o el técnico autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "La incidencia no está en progreso."
                    )
            }
    )
    @PostMapping("/{id}/actions")
    public ResponseEntity<ApiSuccessResponse<IncidentActionResponse>> recordWorkPerformed(
            @Parameter(
                    description = "ID de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody
            RecordIncidentActionRequest request,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        IncidentActionResponse incidentAction = incidentService.recordWorkPerformed(
                id,
                request,
                jwt.getSubject()
        );

        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{actionId}")
                        .buildAndExpand(incidentAction.id())
                        .toUri()
        ).body(
                ApiSuccessResponse.success(
                        incidentAction,
                        "Actuación registrada correctamente."
                )
        );
    }

    /**
     * Marca como resuelta una incidencia en progreso que tiene al menos una actuación de trabajo.
     * Si hay un rechazo vigente, exige una actuación de trabajo posterior a ese rechazo.
     *
     * @param id  ID de la incidencia que se resuelve
     * @param jwt token JWT del técnico de mantenimiento autenticado
     * @return respuesta HTTP 200 con la incidencia resuelta
     */
    @Operation(
            summary = "Resuelve una incidencia",
            description = """
                    El técnico asignado puede resolver una incidencia en progreso si tiene al menos una actuación
                    de trabajo registrada.
                    Si hay un rechazo vigente, exige una actuación de trabajo posterior y conserva el rechazo en
                    el historial.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la incidencia resuelta con su fecha de resolución."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """
                                    El ID no es válido, falta una actuación de trabajo para resolver la incidencia
                                    por primera vez o falta una actuación de trabajo posterior al rechazo para volver
                                    a resolverla.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = """
                                    La operación requiere el rol de técnico de mantenimiento y que la incidencia
                                    esté asignada al técnico autenticado.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe la incidencia o el técnico autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "La incidencia no está en progreso."
                    )
            }
    )
    @PutMapping("/{id}/resolve")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> resolveIncident(
            @Parameter(
                    description = "ID de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.resolveIncident(
                                id,
                                jwt.getSubject()
                        ),
                        "Incidencia resuelta correctamente."
                )
        );
    }

    /**
     * Rechaza la resolución, devuelve la incidencia a {@link IncidentStatus#IN_PROGRESS} y registra una entrada REJ.
     * El correo al técnico asignado y el aviso de Telegram incluyen el mismo código REJ del historial.
     *
     * @param id      ID de la incidencia
     * @param request motivo del rechazo
     * @param jwt     JWT del inspector autenticado
     * @return respuesta HTTP 200 con la incidencia en progreso y los datos del rechazo vigente
     */
    @Operation(
            summary = "Rechaza la resolución de una incidencia",
            description = """
                    El inspector responsable indica el motivo y devuelve una incidencia resuelta a IN_PROGRESS.
                    La incidencia conserva al técnico asignado. El motivo, el inspector y la fecha quedan registrados
                    en el historial con un código REJ consultable desde el detalle de la incidencia.
                    El mismo código figura en el correo al técnico asignado y en el aviso de Telegram.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la incidencia en progreso con el motivo y la fecha del rechazo."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID o el cuerpo de la solicitud no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = """
                                    La operación requiere que el inspector autenticado sea el responsable
                                    de la incidencia.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe la incidencia o el inspector autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "La incidencia no está resuelta."
                    )
            }
    )
    @PutMapping("/{id}/reject-resolution")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> rejectIncidentResolution(
            @Parameter(
                    description = "ID de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody @NonNull
            RejectIncidentResolutionRequest request,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.rejectIncidentResolution(
                                id,
                                request.reason(),
                                jwt.getSubject()
                        ),
                        "Resolución rechazada correctamente."
                )
        );
    }

    /**
     * Cierra una incidencia resuelta a petición de su inspector responsable.
     *
     * @param id  ID de la incidencia que se cierra
     * @param jwt token JWT del inspector autenticado
     * @return respuesta HTTP 200 con la incidencia cerrada
     */
    @Operation(
            summary = "Cierra una incidencia resuelta",
            description = "Cierra una incidencia resuelta cuando lo solicita el inspector responsable."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la incidencia cerrada con su fecha de cierre."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = """
                                    El ID no es válido. Debe ser un número entero. El ID debe ser mayor que cero.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = """
                                    La operación requiere que el inspector autenticado sea el responsable
                                    de la incidencia.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe la incidencia o el inspector autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "La incidencia no está resuelta."
                    )
            }
    )
    @PutMapping("/{id}/close")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> closeIncident(
            @Parameter(
                    description = "ID de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.closeIncident(
                                id,
                                jwt.getSubject()
                        ),
                        "Incidencia cerrada correctamente."
                )
        );
    }
}
