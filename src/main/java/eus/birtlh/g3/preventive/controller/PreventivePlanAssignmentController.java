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
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Controlador REST que expone las operaciones HTTP sobre asignaciones de plantillas preventivas
 * a máquinas.
 *
 * <p>Delega los casos de uso en {@link PreventivePlanAssignmentService} y devuelve sus
 * resultados mediante el contrato estándar {@link ApiSuccessResponse}.</p>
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

    /**
     * Obtiene una página de asignaciones de planes preventivos registradas.
     *
     * @param page índice de página basado en cero
     * @param size número de asignaciones por página
     * @return respuesta HTTP 200 con la página de asignaciones y su marca temporal
     */
    @Operation(
            summary = "Obtiene asignaciones preventivas paginadas",
            description = "Devuelve una página de asignaciones de planes preventivos a máquinas, ordenada por identificador."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Asignaciones preventivas obtenidas correctamente."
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
    })
    @GetMapping
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanAssignmentResponse>>> findAllPreventivePlanAssignments(
            @Parameter(
                    description = "Índice de página basado en cero.",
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
                    description = "Número de asignaciones preventivas por página.",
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
                        preventivePlanAssignmentService.getAllPreventivePlanAssignments(page, size),
                        "Asignaciones de planes preventivos obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una asignación de plan preventivo por su identificador.
     *
     * @param id identificador positivo de la asignación solicitada
     * @return respuesta HTTP 200 con la asignación y su marca temporal
     */
    @Operation(
            summary = "Obtiene una asignación preventiva por identificador",
            description = "Devuelve los datos de la asignación de un plan preventivo a una máquina."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Asignación preventiva obtenida correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador no es válido."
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
                    description = "No existe una asignación preventiva con el identificador indicado."
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<PreventivePlanAssignmentResponse>> findPreventivePlanAssignmentById(
            @Parameter(
                    description = "Identificador técnico de la asignación preventiva.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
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
     * Obtiene una asignación de plan preventivo por su código funcional.
     *
     * @param preventivePlanAssignmentCode código con el prefijo {@code PPA} seguido de siete dígitos
     * @return respuesta HTTP 200 con la asignación y su marca temporal
     */
    @Operation(
            summary = "Obtiene una asignación preventiva por código funcional",
            description = "Permite al administrador consultar una asignación activa o inactiva por su código funcional."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Asignación de plan preventivo obtenida correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El código funcional tiene un formato inválido."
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
                    description = "No existe una asignación con el código funcional indicado."
            )
    })
    @GetMapping("/by-code/{preventivePlanAssignmentCode}")
    public ResponseEntity<ApiSuccessResponse<PreventivePlanAssignmentResponse>> findPreventivePlanAssignmentByCode(
            @Parameter(
                    description = "Prefijo PPA en mayúsculas o minúsculas seguido de siete dígitos.",
                    example = "PPA0000001"
            )
            @PathVariable
            @Pattern(
                    regexp = "(?i)PPA\\d{7}",
                    message = "El código debe tener el formato PPA seguido de siete dígitos."
            )
            String preventivePlanAssignmentCode
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventivePlanAssignmentService.getPreventivePlanAssignmentByCode(preventivePlanAssignmentCode),
                        "Asignación de plan preventivo obtenida correctamente."

                )
        );
    }

    /**
     * Obtiene una página de asignaciones preventivas según su estado de activación.
     *
     * @param active {@code true} para las asignaciones activas; {@code false} para las inactivas
     * @param page índice de página basado en cero
     * @param size número de asignaciones por página
     * @return respuesta HTTP 200 con la página de asignaciones y su marca temporal
     */
    @Operation(
            summary = "Filtra asignaciones preventivas por disponibilidad",
            description = "Devuelve una página de asignaciones preventivas según estén activas o inactivas."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Asignaciones preventivas obtenidas correctamente."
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
    })
    @GetMapping("/by-status")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanAssignmentResponse>>> findPreventivePlanAssignmentsByActive(
            @Parameter(
                    description = "Disponibilidad de la asignación preventiva.",
                    example = "true"
            )
            @RequestParam("active")
            boolean active,

            @Parameter(
                    description = "Índice de página basado en cero.",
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
                    description = "Número de asignaciones preventivas por página.",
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
                        preventivePlanAssignmentService.getPreventivePlanAssignmentsByActive(page, size, active),
                        "Asignaciones de planes preventivos obtenidas correctamente."                )
        );
    }

    /**
     * Obtiene una página de asignaciones preventivas configuradas para una máquina.
     *
     * @param machineId identificador positivo de la máquina con la que filtrar
     * @param page índice de página basado en cero
     * @param size número de asignaciones por página
     * @return respuesta HTTP 200 con la página de asignaciones y su marca temporal
     */
    @Operation(
            summary = "Filtra asignaciones preventivas por máquina",
            description = "Devuelve una página de asignaciones preventivas configuradas para la máquina indicada."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Asignaciones preventivas obtenidas correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador de máquina o los parámetros de paginación no son válidos."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "La operación requiere el rol de administrador."
            )
    })
    @GetMapping("/by-machine/{machineId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanAssignmentResponse>>> findPreventivePlanAssignmentsByMachineId(
            @Parameter(
                    description = "Identificador técnico de la máquina.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long machineId,

            @Parameter(
                    description = "Índice de página basado en cero.",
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
                    description = "Número de asignaciones preventivas por página.",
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
                        preventivePlanAssignmentService.getPreventivePlanAssignmentsByMachineId(page, size, machineId),
                        "Asignaciones de planes preventivos obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de asignaciones configuradas a partir de una plantilla preventiva.
     *
     * @param preventivePlanId identificador positivo de la plantilla con la que filtrar
     * @param page índice de página basado en cero
     * @param size número de asignaciones por página
     * @return respuesta HTTP 200 con la página de asignaciones y su marca temporal
     */
    @Operation(
            summary = "Filtra asignaciones por plan preventivo",
            description = "Devuelve una página de asignaciones configuradas a partir del plan preventivo indicado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Asignaciones preventivas obtenidas correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador del plan preventivo o los parámetros de paginación no son válidos."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "La operación requiere el rol de administrador."
            )
    })
    @GetMapping("/by-preventive-plan/{preventivePlanId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanAssignmentResponse>>> findPreventivePlanAssignmentsByPreventivePlanId(
            @Parameter(
                    description = "Identificador técnico del plan preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long preventivePlanId,

            @Parameter(
                    description = "Índice de página basado en cero.",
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
                    description = "Número de asignaciones preventivas por página.",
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
                        preventivePlanAssignmentService.getPreventivePlanAssignmentsByPreventivePlanId(page, size, preventivePlanId),
                        "Asignaciones de planes preventivos obtenidas correctamente."
                )
        );
    }

    /**
     * Asigna una plantilla preventiva a una máquina con su planificación inicial.
     *
     * @param request datos validados de la plantilla, máquina y calendario de la asignación
     * @return respuesta HTTP 201 con la asignación creada, su marca temporal y la cabecera
     * {@code Location} del recurso
     */
    @Operation(
            summary = "Asigna un plan preventivo a una máquina",
            description = "Crea una asignación activa entre un plan preventivo y una máquina con el calendario indicado. " +
                    "El servidor genera su código funcional y lo devuelve en la respuesta."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Asignación preventiva creada correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "La solicitud no es válida."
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
                    description = "El plan o la máquina no están activos, o ya existe la asignación indicada."
            )
    })
    @PostMapping
    public ResponseEntity<ApiSuccessResponse<PreventivePlanAssignmentResponse>> createPreventivePlanAssignment(
            @Valid
            @RequestBody CreatePreventivePlanAssignmentRequest request
    ) {
        PreventivePlanAssignmentResponse preventivePlanAssignment = preventivePlanAssignmentService.createPreventivePlanAssignment(request);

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
     * Actualiza el calendario y la activación de una asignación preventiva existente.
     *
     * <p>La activación exige que el plan asociado esté activo y la máquina en estado
     * {@code ACTIVE}; la desactivación está permitida independientemente de ambos estados.</p>
     *
     * @param id identificador positivo de la asignación que se desea actualizar
     * @param request datos validados con los que actualizar el calendario y la activación
     * @return respuesta HTTP 200 con la asignación actualizada y su marca temporal
     */
    @Operation(
            summary = "Actualiza una asignación preventiva",
            description = "Actualiza el calendario y la disponibilidad de una asignación preventiva existente. Para activarla, el plan asociado debe estar activo y la máquina en estado ACTIVE; la desactivación está siempre permitida."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Asignación preventiva actualizada correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador o la solicitud no son válidos."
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
                    responseCode = "409",
                    description = "No se puede activar la asignación porque su plan está inactivo o su máquina no está activa."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe una asignación preventiva con el identificador indicado."
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<PreventivePlanAssignmentResponse>> updatePreventivePlanAssignment(
            @Parameter(
                    description = "Identificador técnico de la asignación preventiva.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody UpdatePreventivePlanAssignmentRequest request
    ) {
        PreventivePlanAssignmentResponse preventivePlanAssignment = preventivePlanAssignmentService.updatePreventivePlanAssignment(id, request);

        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventivePlanAssignment,
                        "Asignación de plan preventivo actualizada correctamente."
                )
        );
    }
}
