package eus.birtlh.g3.preventive.controller;

import eus.birtlh.g3.common.PaginationConstants;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.preventive.PreventiveGenerationService;
import eus.birtlh.g3.preventive.PreventiveService;
import eus.birtlh.g3.preventive.PreventiveStatus;
import eus.birtlh.g3.preventive.dto.execution.AssignInspectorToPreventiveRequest;
import eus.birtlh.g3.preventive.dto.execution.GeneratePreventivesResponse;
import eus.birtlh.g3.preventive.dto.execution.PreventiveResponse;
import eus.birtlh.g3.preventive.dto.execution.RecordPreventiveWorkRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;
import java.util.List;

/**
 * Expone las consultas y las operaciones de ejecución de preventivos.
 * La generación manual usa el mismo servicio que la generación programada.
 */
@Tag(
        name = "Preventivos",
        description = "Consulta y ciclo de ejecución de los mantenimientos preventivos."
)
@RestController
@RequestMapping("/api/preventives")
@RequiredArgsConstructor
public class PreventiveController {

    private final PreventiveService preventiveService;
    private final PreventiveGenerationService preventiveGenerationService;

    /**
     * Obtiene los estados de ejecución disponibles para su selección en la API.
     *
     * @return respuesta HTTP 200 con las opciones de catálogo de estados
     */
    @Operation(
            summary = "Obtiene los estados de preventivos",
            description = "Devuelve el catálogo de estados disponibles para las ejecuciones preventivas."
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
                            description = "La operación requiere el rol de administrador o inspector."
                    )
            }
    )
    @GetMapping("/statuses")
    public ResponseEntity<ApiSuccessResponse<List<CatalogOptionResponse>>> getAllStatuses() {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventiveService.getAllStatuses(),
                        "Estados de preventivos obtenidos correctamente."
                )
        );
    }

    // Consultas administrativas.
    // TODO: Validar el desplazamiento (long) page * size en todos los listados paginados
    //  y devolver HTTP 400 si supera Integer.MAX_VALUE.

    /**
     * Obtiene una página de preventivos registrados.
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de preventivos por página
     * @return respuesta HTTP 200 con una página de preventivos, que puede estar vacía
     */
    @Operation(
            summary = "Obtiene preventivos paginados",
            description = "Devuelve una página de ejecuciones preventivas. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de preventivos, que puede estar vacía."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findAllPreventives(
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
                    description = "Número de preventivos por página.",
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
                        preventiveService.getAllPreventives(page, size),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos cuyo código funcional contiene el texto indicado.
     *
     * @param codeFragment texto de búsqueda del código funcional
     * @param page         número de página. La primera página es la 0.
     * @param size         número de preventivos por página
     * @return respuesta HTTP 200 con una página de preventivos coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Busca preventivos por código funcional",
            description = "Devuelve una página de preventivos de cualquier estado cuyo código funcional contiene el texto indicado, sin distinguir entre mayúsculas y minúsculas. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de preventivos, que puede estar vacía."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findPreventivesByCode(
            @Parameter(
                    description = "Texto de búsqueda del código funcional.",
                    example = "PRV0032"
            )
            @RequestParam("code")
            @NotBlank(message = "El texto de búsqueda del código funcional es obligatorio.")
            @Size(
                    max = 10,
                    message = "El texto de búsqueda del código funcional no puede superar los {max} caracteres."
            )
            String codeFragment,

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
                    description = "Número de preventivos por página.",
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
                        preventiveService.getPreventivesByCode(
                                page,
                                size,
                                codeFragment
                        ),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos asociados a una plantilla preventiva.
     *
     * @param preventivePlanId ID de la plantilla preventiva con la que filtrar
     * @param page             número de página. La primera página es la 0.
     * @param size             número de preventivos por página
     * @return respuesta HTTP 200 con una página de preventivos, que puede estar vacía
     */
    @Operation(
            summary = "Filtra preventivos por plan preventivo",
            description = "Devuelve una página de preventivos asociados a la plantilla preventiva indicada. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de preventivos, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID del plan preventivo o los parámetros de paginación no son válidos."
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
    @GetMapping("/by-plan/{preventivePlanId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findPreventivesByPreventivePlanId(
            @Parameter(
                    description = "ID del plan preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long preventivePlanId,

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
                    description = "Número de preventivos por página.",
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
                        preventiveService.getPreventivesByPreventivePlanId(
                                page,
                                size,
                                preventivePlanId
                        ),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Lista preventivos por ID de máquina.
     *
     * @param machineId ID de la máquina
     * @param page      número de página. La primera página es la 0.
     * @param size      número de preventivos por página
     * @return respuesta HTTP 200 con una página de preventivos, que puede estar vacía
     */
    @Operation(
            summary = "Lista preventivos por máquina",
            description = "Disponible para administradores. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de preventivos, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID de la máquina o los parámetros de paginación no son válidos."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findPreventivesByMachineId(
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
                    description = "Número de preventivos por página.",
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
                        preventiveService.getPreventivesByMachineId(
                                page,
                                size,
                                machineId
                        ),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos según su estado.
     *
     * @param status estado obligatorio con el que filtrar los preventivos
     * @param page   número de página. La primera página es la 0.
     * @param size   número de preventivos por página
     * @return respuesta HTTP 200 con una página de preventivos, que puede estar vacía
     */
    @Operation(
            summary = "Filtra preventivos por estado",
            description = "Devuelve una página de preventivos que se encuentran en el estado indicado. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de preventivos, que puede estar vacía."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findPreventivesByStatus(
            @Parameter(
                    description = "Estado de ejecución por el que filtrar.",
                    example = "PENDING"
            )
            @RequestParam("status")
            PreventiveStatus status,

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
                    description = "Número de preventivos por página.",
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
                        preventiveService.getPreventivesByStatus(
                                page,
                                size,
                                status
                        ),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos asignados a un inspector.
     *
     * @param inspectorId ID del inspector con el que filtrar
     * @param page        número de página. La primera página es la 0.
     * @param size        número de preventivos por página
     * @return respuesta HTTP 200 con una página de preventivos, que puede estar vacía
     */
    @Operation(
            summary = "Filtra preventivos por inspector asignado",
            description = "Devuelve una página de preventivos asignados al inspector indicado. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de preventivos, que puede estar vacía."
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
    @GetMapping("/by-inspector/{inspectorId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findPreventivesByAssignedInspectorId(
            @Parameter(
                    description = "ID del inspector asignado.",
                    example = "4"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long inspectorId,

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
                    description = "Número de preventivos por página.",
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
                        preventiveService.getPreventivesByAssignedInspectorId(
                                page,
                                size,
                                inspectorId
                        ),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos cuya fecha prevista está comprendida en un rango
     * inclusivo.
     *
     * @param from fecha inicial del rango, incluida, en formato ISO-8601 ({@code yyyy-MM-dd})
     * @param to   fecha final del rango, incluida, en formato ISO-8601 ({@code yyyy-MM-dd})
     * @param page número de página. La primera página es la 0.
     * @param size número de preventivos por página
     * @return respuesta HTTP 200 con una página de preventivos, que puede estar vacía
     */
    @Operation(
            summary = "Filtra preventivos por fecha prevista",
            description = "Devuelve una página de preventivos cuya fecha prevista está incluida en el rango indicado. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de preventivos, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Las fechas, el rango de fechas o los parámetros de paginación no son válidos."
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
    @GetMapping("/by-due-date")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findPreventivesByDueDate(
            @Parameter(
                    description = "Fecha inicial del rango, incluida, en formato ISO-8601.",
                    example = "2026-12-01"
            )
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @Parameter(
                    description = "Fecha final del rango, incluida, en formato ISO-8601.",
                    example = "2026-12-31"
            )
            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,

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
                    description = "Número de preventivos por página.",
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
                        preventiveService.getPreventivesByDueDate(
                                page,
                                size,
                                from,
                                to
                        ),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene un preventivo por su ID.
     *
     * @param id ID del preventivo solicitado
     * @return respuesta HTTP 200 con el preventivo
     */
    @Operation(
            summary = "Obtiene un preventivo por ID",
            description = "Devuelve los datos de la ejecución preventiva solicitada."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve los datos del preventivo solicitado."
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
                            description = "La operación requiere el rol de administrador."
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe un preventivo con el ID indicado."
                    )
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<PreventiveResponse>> findPreventiveById(
            @Parameter(
                    description = "ID del preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventiveService.getPreventiveById(id),
                        "Preventivo obtenido correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos asignados al inspector autenticado.
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de preventivos por página
     * @param jwt  token cuyo sujeto identifica al inspector autenticado
     * @return respuesta HTTP 200 con una página de preventivos asignados, que puede estar vacía
     */
    @Operation(
            summary = "Obtiene los preventivos del inspector autenticado",
            description = "Devuelve los preventivos asignados al inspector autenticado. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de preventivos asignados, que puede estar vacía."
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
    @GetMapping("/me")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findMyPreventives(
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
                    description = "Número de preventivos por página.",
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
                        preventiveService.getPreventivesByAuthenticatedAssignedInspector(
                                page,
                                size,
                                jwt.getSubject(),
                                null
                        ),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Busca preventivos asignados al inspector autenticado por código funcional.
     *
     * @param codeFragment texto de búsqueda del código funcional
     * @param page         número de página. La primera página es la 0.
     * @param size         número de preventivos por página
     * @param jwt          token cuyo sujeto identifica al inspector autenticado
     * @return respuesta HTTP 200 con una página de preventivos coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Busca preventivos asignados al inspector autenticado por código funcional",
            description = "Devuelve preventivos asignados al inspector autenticado. "
                    + "Busca por coincidencia parcial del código funcional sin distinguir entre mayúsculas y minúsculas."
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de preventivos, que puede estar vacía."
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
    @GetMapping("/me/by-code")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findMyPreventivesByCode(
            @Parameter(
                    description = "Texto de búsqueda del código funcional. "
                            + "Debe contener entre 1 y 10 caracteres y no estar en blanco.",
                    example = "PRV00"
            )
            @RequestParam("code")
            @NotBlank(message = "El texto de búsqueda del código funcional es obligatorio.")
            @Size(
                    max = 10,
                    message = "El texto de búsqueda del código funcional no puede superar los {max} caracteres."
            )
            String codeFragment,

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
                    description = "Número de preventivos por página.",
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
                        preventiveService.getPreventivesByAuthenticatedAssignedInspector(
                                page,
                                size,
                                jwt.getSubject(),
                                codeFragment
                        ),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Filtra preventivos asignados al inspector autenticado por estado.
     *
     * @param status estado por el que filtrar
     * @param page   número de página. La primera página es la 0.
     * @param size   número de preventivos por página
     * @param jwt    token cuyo sujeto identifica al inspector autenticado
     * @return respuesta HTTP 200 con una página de preventivos coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Filtra preventivos asignados al inspector autenticado por estado",
            description = "Devuelve preventivos asignados al inspector autenticado. "
                    + "Incluye solo los registros en el estado indicado. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de preventivos, que puede estar vacía."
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
                            description = "La operación requiere el rol de inspector."
                    )
            }
    )
    @GetMapping("/me/by-status")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findMyPreventivesByStatus(
            @Parameter(
                    description = "Estado de ejecución por el que filtrar.",
                    example = "IN_PROGRESS"
            )
            @RequestParam("status")
            PreventiveStatus status,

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
                    description = "Número de preventivos por página.",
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
                        preventiveService.getAssignedPreventivesByStatus(
                                page,
                                size,
                                jwt.getSubject(),
                                status
                        ),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos asignados por el administrador autenticado.
     *
     * <p>El administrador se identifica a partir del sujeto del JWT, sin admitir un
     * ID de administrador en la petición.</p>
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de preventivos por página
     * @param jwt  token del administrador autenticado
     * @return respuesta HTTP 200 con la página de preventivos asignados por el administrador,
     * incluida la fecha de la asignación vigente de cada preventivo
     */
    @Operation(
            summary = "Obtiene los preventivos asignados por el administrador autenticado",
            description = "Devuelve una página de preventivos cuya asignación vigente fue realizada por el administrador autenticado. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de preventivos, que puede estar vacía."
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
    @GetMapping("/assigned-by-me")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findPreventivesAssignedByMe(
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
                    description = "Número de preventivos por página.",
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
                        preventiveService.getPreventivesAssignedByAuthenticatedAdministrator(
                                page,
                                size,
                                jwt.getSubject()
                        ),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Ejecuta la generación manual de los preventivos elegibles.
     *
     * @return respuesta HTTP 200 con el número de preventivos generados en esta ejecución
     */
    @Operation(
            summary = "Genera preventivos manualmente",
            description = "Permite al administrador generar los preventivos elegibles en ese momento con las mismas reglas que la generación programada."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve el número de preventivos generados en esta ejecución. Puede ser 0."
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
    @PostMapping("/generate")
    public ResponseEntity<ApiSuccessResponse<GeneratePreventivesResponse>> generatePreventives() {
        int generatedCount = preventiveGenerationService.generatePendingPreventives();

        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        new GeneratePreventivesResponse(generatedCount),
                        "Generación de preventivos finalizada."
                )
        );
    }

    /**
     * Asigna un inspector habilitado a un preventivo pendiente o cambia el responsable
     * de un preventivo asignado o en progreso.
     *
     * @param id                                 ID del preventivo al que se asignará el inspector
     * @param assignInspectorToPreventiveRequest solicitud con el ID del inspector que recibirá la asignación
     * @param jwt                                token del administrador autenticado
     * @return respuesta HTTP 200 con el preventivo actualizado
     */
    @Operation(
            summary = "Asigna o reasigna el inspector de un preventivo",
            description = "En PENDING, asignar un inspector habilitado cambia el estado a ASSIGNED. "
                    + "En ASSIGNED o IN_PROGRESS, la reasignación conserva el estado, el trabajo, la fecha de inicio y las incidencias vinculadas. "
                    + "Repetir la petición con el inspector vigente habilitado conserva los datos y evita una segunda notificación."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve el preventivo con el inspector y el administrador de la asignación vigente."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID o el cuerpo de la solicitud no son válidos, o el usuario indicado no es un inspector habilitado."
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
                            description = "No existe el preventivo, el inspector o el administrador autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "El preventivo está completado."
                    )
            }
    )
    @PutMapping("/{id}/assignment")
    public ResponseEntity<ApiSuccessResponse<PreventiveResponse>> assignInspectorToPreventive(
            @Parameter(
                    description = "ID del preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody
            AssignInspectorToPreventiveRequest assignInspectorToPreventiveRequest,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventiveService.assignInspectorToPreventive(
                                id,
                                assignInspectorToPreventiveRequest,
                                jwt.getSubject()
                        ),
                        "Asignación del inspector registrada correctamente."
                )
        );
    }

    /**
     * Inicia un preventivo que ya tiene un inspector asignado.
     *
     * @param id  ID del preventivo que se desea iniciar
     * @param jwt token del inspector autenticado que solicita el inicio
     * @return respuesta HTTP 200 con el preventivo iniciado
     */
    @Operation(
            summary = "Inicia un preventivo asignado",
            description = "Inicia la ejecución de un preventivo asignado al inspector autenticado."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve el preventivo en progreso con su fecha de inicio."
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
                            description = "La operación requiere el rol de inspector y que el preventivo esté asignado al inspector autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe el preventivo o el inspector autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "El preventivo no está en estado ASSIGNED."
                    )
            }
    )
    @PutMapping("/{id}/start")
    public ResponseEntity<ApiSuccessResponse<PreventiveResponse>> startPreventive(
            @Parameter(
                    description = "ID del preventivo.",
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
                        preventiveService.startPreventive(id, jwt.getSubject()),
                        "Preventivo iniciado correctamente."
                )
        );
    }

    /**
     * Registra o corrige el trabajo realizado en un preventivo en progreso.
     *
     * @param id                          ID del preventivo en el que se registra el trabajo
     * @param recordPreventiveWorkRequest solicitud con la descripción del trabajo realizado
     * @param jwt                         token del inspector autenticado que registra el trabajo
     * @return respuesta HTTP 200 con el preventivo actualizado
     */
    @Operation(
            summary = "Registra el trabajo realizado en un preventivo",
            description = "Registra o corrige el informe de trabajo de un preventivo en progreso asignado al inspector autenticado."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve el preventivo con el trabajo realizado actualizado."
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
                            description = "La operación requiere el rol de inspector y que el preventivo esté asignado al inspector autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe el preventivo o el inspector autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "El preventivo no está en progreso."
                    )
            }
    )
    @PutMapping("/{id}/work-performed")
    public ResponseEntity<ApiSuccessResponse<PreventiveResponse>> recordWorkPerformed(
            @Parameter(
                    description = "ID del preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody
            RecordPreventiveWorkRequest recordPreventiveWorkRequest,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventiveService.recordWorkPerformed(
                                id,
                                recordPreventiveWorkRequest,
                                jwt.getSubject()
                        ),
                        "Trabajo registrado correctamente."
                )
        );
    }

    /**
     * Completa un preventivo en progreso que tiene trabajo registrado.
     *
     * @param id  ID del preventivo que se desea completar
     * @param jwt token del inspector autenticado que solicita la finalización
     * @return respuesta HTTP 200 con el preventivo completado
     */
    @Operation(
            summary = "Completa un preventivo en progreso",
            description = "Completa un preventivo en progreso asignado al inspector autenticado, siempre que tenga trabajo registrado."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve el preventivo completado con su fecha de finalización."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID no es válido o el preventivo no tiene trabajo registrado."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "La operación requiere el rol de inspector y que el preventivo esté asignado al inspector autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe el preventivo o el inspector autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "El preventivo no está en progreso."
                    )
            }
    )
    @PutMapping("/{id}/completion")
    public ResponseEntity<ApiSuccessResponse<PreventiveResponse>> completePreventive(
            @Parameter(
                    description = "ID del preventivo.",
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
                        preventiveService.completePreventive(id, jwt.getSubject()),
                        "Preventivo completado correctamente."
                )
        );
    }
}
