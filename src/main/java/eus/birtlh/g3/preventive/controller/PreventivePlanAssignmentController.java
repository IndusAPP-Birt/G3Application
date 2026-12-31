package eus.birtlh.g3.preventive.controller;

import eus.birtlh.g3.common.PaginationConstants;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.preventive.PreventivePlanAssignmentService;
import eus.birtlh.g3.preventive.dto.assignment.CreatePreventivePlanAssignmentRequest;
import eus.birtlh.g3.preventive.dto.assignment.UpdatePreventivePlanAssignmentRequest;
import eus.birtlh.g3.preventive.dto.assignment.PreventivePlanAssignmentResponse;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Expone la gestión de las asignaciones de planes preventivos a máquinas.
 */
@Tag(
        name = "Asignaciones de planes preventivos",
        description = "Configuración de plantillas preventivas en máquinas y de su calendario de ejecución."
)
@RestController
@RequestMapping("/api/preventive-plan-assignments")
@RequiredArgsConstructor
public class PreventivePlanAssignmentController {

    private final PreventivePlanAssignmentService preventivePlanAssignmentService;

    // TODO: Validar el desplazamiento (long) page * size en todos los listados paginados
    //  y devolver HTTP 400 si supera Integer.MAX_VALUE.

    /**
     * Obtiene una página de asignaciones de planes preventivos registradas.
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de asignaciones por página
     * @return respuesta HTTP 200 con una página de asignaciones, que puede estar vacía
     */
    @Operation(
            summary = "Obtiene asignaciones preventivas paginadas",
            description = "Devuelve una página de asignaciones de planes preventivos a máquinas. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de asignaciones, que puede estar vacía."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanAssignmentResponse>>> findAllPreventivePlanAssignments(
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
                    description = "Número de asignaciones por página.",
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
                        preventivePlanAssignmentService.getAllPreventivePlanAssignments(page, size),
                        "Asignaciones de planes preventivos obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una asignación de plan preventivo por su ID.
     *
     * @param id ID de la asignación solicitada
     * @return respuesta HTTP 200 con la asignación
     */
    @Operation(
            summary = "Obtiene una asignación preventiva por ID",
            description = "Devuelve los datos de la asignación de un plan preventivo a una máquina."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve los datos de la asignación solicitada."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID debe ser un número entero mayor que cero."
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
                            description = "No existe una asignación preventiva con el ID indicado."
                    )
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<PreventivePlanAssignmentResponse>> findPreventivePlanAssignmentById(
            @Parameter(
                    description = "ID de la asignación preventiva.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventivePlanAssignmentService.getPreventivePlanAssignmentById(id),
                        "Asignación de plan preventivo obtenida correctamente."
                )
        );
    }

    /**
     * Obtiene una página de asignaciones preventivas cuyo código funcional contiene el texto indicado.
     *
     * @param codeFragment texto de búsqueda del código funcional
     * @param page         número de página. La primera página es la 0.
     * @param size         número de asignaciones por página
     * @return respuesta HTTP 200 con una página de asignaciones coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Busca asignaciones preventivas por código funcional",
            description = "Devuelve una página de asignaciones activas e inactivas cuyo código funcional contiene el texto indicado, sin distinguir entre mayúsculas y minúsculas. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de asignaciones, que puede estar vacía."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanAssignmentResponse>>> findPreventivePlanAssignmentsByCode(
            @Parameter(
                    description = "Texto de búsqueda del código funcional.",
                    example = "PPA00001"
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
                    description = "Número de asignaciones por página.",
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
                        preventivePlanAssignmentService.getPreventivePlanAssignmentsByCode(
                                page,
                                size,
                                codeFragment
                        ),
                        "Asignaciones de planes preventivos obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de asignaciones preventivas según su estado de activación.
     *
     * @param active {@code true} para las asignaciones activas; {@code false} para las inactivas
     * @param page   número de página. La primera página es la 0.
     * @param size   número de asignaciones por página
     * @return respuesta HTTP 200 con una página de asignaciones, que puede estar vacía
     */
    @Operation(
            summary = "Filtra asignaciones preventivas por estado de activación",
            description = "Devuelve una página de asignaciones preventivas según estén activas o inactivas. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de asignaciones, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El estado de activación o los parámetros de paginación no son válidos."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanAssignmentResponse>>> findPreventivePlanAssignmentsByActive(
            @Parameter(
                    description = "Estado de activación de la asignación preventiva.",
                    example = "true"
            )
            @RequestParam("active")
            boolean active,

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
                    description = "Número de asignaciones por página.",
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
                        preventivePlanAssignmentService.getPreventivePlanAssignmentsByActive(
                                page,
                                size,
                                active
                        ),
                        "Asignaciones de planes preventivos obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de asignaciones preventivas configuradas para una máquina.
     *
     * @param machineId ID de la máquina con la que filtrar
     * @param page      número de página. La primera página es la 0.
     * @param size      número de asignaciones por página
     * @return respuesta HTTP 200 con una página de asignaciones, que puede estar vacía
     */
    @Operation(
            summary = "Filtra asignaciones preventivas por máquina",
            description = "Devuelve una página de asignaciones preventivas configuradas para la máquina indicada. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de asignaciones, que puede estar vacía."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanAssignmentResponse>>> findPreventivePlanAssignmentsByMachineId(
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
                    description = "Número de asignaciones por página.",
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
                        preventivePlanAssignmentService.getPreventivePlanAssignmentsByMachineId(
                                page,
                                size,
                                machineId
                        ),
                        "Asignaciones de planes preventivos obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de asignaciones configuradas a partir de una plantilla preventiva.
     *
     * @param preventivePlanId ID de la plantilla con la que filtrar
     * @param page             número de página. La primera página es la 0.
     * @param size             número de asignaciones por página
     * @return respuesta HTTP 200 con una página de asignaciones, que puede estar vacía
     */
    @Operation(
            summary = "Filtra asignaciones por plan preventivo",
            description = "Devuelve una página de asignaciones configuradas a partir del plan preventivo indicado. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de asignaciones, que puede estar vacía."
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
    @GetMapping("/by-preventive-plan/{preventivePlanId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanAssignmentResponse>>> findPreventivePlanAssignmentsByPreventivePlanId(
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
                    description = "Número de asignaciones por página.",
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
                        preventivePlanAssignmentService.getPreventivePlanAssignmentsByPreventivePlanId(
                                page,
                                size,
                                preventivePlanId
                        ),
                        "Asignaciones de planes preventivos obtenidas correctamente."
                )
        );
    }

    /**
     * Asigna una plantilla preventiva a una máquina con su planificación inicial.
     *
     * @param createPreventivePlanAssignmentRequest datos validados de la plantilla, máquina y calendario de la asignación
     * @return respuesta HTTP 201 con la asignación creada y su URL en la cabecera {@code Location}
     */
    @Operation(
            summary = "Asigna un plan preventivo a una máquina",
            description = "Crea una asignación activa entre un plan preventivo y una máquina con el calendario indicado. "
                    + "Requiere un plan activo y una máquina en estado ACTIVE."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Devuelve la asignación creada.",
                            headers = @Header(
                                    name = "Location",
                                    description = "URL de consulta de la asignación creada.",
                                    schema = @Schema(type = "string", format = "uri")
                            )
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El cuerpo de la solicitud no es válido."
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
                            description = "No existe el plan preventivo o la máquina indicados."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "El plan está inactivo, la máquina no está activa o ya existe una asignación para ese plan y esa máquina."
                    )
            }
    )
    @PostMapping
    public ResponseEntity<ApiSuccessResponse<PreventivePlanAssignmentResponse>> createPreventivePlanAssignment(
            @Valid
            @RequestBody
            CreatePreventivePlanAssignmentRequest createPreventivePlanAssignmentRequest
    ) {
        PreventivePlanAssignmentResponse preventivePlanAssignment =
                preventivePlanAssignmentService.createPreventivePlanAssignment(
                        createPreventivePlanAssignmentRequest
                );

        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(preventivePlanAssignment.id())
                        .toUri()
        ).body(
                ApiSuccessResponse.success(
                        preventivePlanAssignment,
                        "Asignación de plan preventivo creada correctamente."
                )
        );
    }

    /**
     * Actualiza el calendario y el estado de activación de una asignación preventiva existente.
     *
     * <p>El plan preventivo y la máquina asociados se mantienen al actualizar la asignación.</p>
     *
     * <p>La activación exige que el plan asociado esté activo y la máquina en estado
     * {@code ACTIVE}; la desactivación está permitida independientemente de ambos estados.</p>
     *
     * @param id                                    ID de la asignación que se desea actualizar
     * @param updatePreventivePlanAssignmentRequest datos validados con los que actualizar el calendario y el estado de activación
     * @return respuesta HTTP 200 con la asignación actualizada
     */
    @Operation(
            summary = "Actualiza una asignación preventiva",
            description = "Actualiza el calendario y el estado de activación de una asignación preventiva existente. "
                    + "Si se solicita active=true, el plan asociado debe estar activo y la máquina en estado ACTIVE. "
                    + "La desactivación se permite en cualquier estado del plan y de la máquina."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la asignación con su calendario y estado de activación actualizados."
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
                            description = "La operación requiere el rol de administrador."
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe una asignación preventiva con el ID indicado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "No se puede activar la asignación porque su plan está inactivo o su máquina no está activa."
                    )
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<PreventivePlanAssignmentResponse>> updatePreventivePlanAssignment(
            @Parameter(
                    description = "ID de la asignación preventiva.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody
            UpdatePreventivePlanAssignmentRequest updatePreventivePlanAssignmentRequest
    ) {
        PreventivePlanAssignmentResponse preventivePlanAssignment =
                preventivePlanAssignmentService.updatePreventivePlanAssignment(
                        id,
                        updatePreventivePlanAssignmentRequest
                );

        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventivePlanAssignment,
                        "Asignación de plan preventivo actualizada correctamente."
                )
        );
    }
}
