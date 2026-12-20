package eus.birtlh.g3.preventive.controller;

import eus.birtlh.g3.common.PaginationConstants;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.preventive.PreventivePlanService;
import eus.birtlh.g3.preventive.PreventiveValidationConstraints;
import eus.birtlh.g3.preventive.dto.plan.CreatePreventivePlanRequest;
import eus.birtlh.g3.preventive.dto.plan.UpdatePreventivePlanRequest;
import eus.birtlh.g3.preventive.dto.plan.PreventivePlanResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Expone las consultas y las operaciones de gestión de planes preventivos.
 */
@Tag(
        name = "Planes preventivos",
        description = "Gestión de las plantillas que definen los mantenimientos preventivos."
)
@RestController
@RequestMapping("/api/preventive-plans")
@RequiredArgsConstructor
public class PreventivePlanController {

    private final PreventivePlanService preventivePlanService;

    /**
     * Obtiene una página de plantillas preventivas registradas.
     *
     * @param page Número de página. La primera página es la 0.
     * @param size número de plantillas preventivas por página
     * @return respuesta HTTP 200 con la página de plantillas
     */
    @Operation(
            summary = "Obtiene planes preventivos paginados",
            description = "Devuelve una página de plantillas preventivas ordenada por ID descendente."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Devuelve una página de planes preventivos, que puede estar vacía."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanResponse>>> findAllPreventivePlans(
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
                    description = "Número de planes preventivos por página.",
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
                        preventivePlanService.getAllPreventivePlans(page, size),
                        "Planes preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una plantilla preventiva por su ID.
     *
     * @param id ID de la plantilla preventiva solicitada
     * @return respuesta HTTP 200 con la plantilla
     */
    @Operation(
            summary = "Obtiene un plan preventivo por ID",
            description = "Devuelve los datos de la plantilla preventiva solicitada."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Devuelve los datos del plan preventivo solicitado."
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
                    description = "No existe un plan preventivo con el ID indicado."
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<PreventivePlanResponse>> findPreventivePlanById(
            @Parameter(
                    description = "ID del plan preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventivePlanService.getPreventivePlanById(id),
                        "Plan preventivo obtenido correctamente."
                )
        );
    }

    /**
     * Obtiene una página de planes preventivos cuyo código funcional contiene el texto indicado.
     *
     * @param code texto de búsqueda del código funcional
     * @param page Número de página. La primera página es la 0.
     * @param size número de planes preventivos por página
     * @return respuesta HTTP 200 con una página de planes preventivos coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Busca planes preventivos por código funcional",
            description = """
                    Devuelve una página de planes preventivos cuyo código funcional contiene el texto indicado,
                    sin distinguir entre mayúsculas y minúsculas.
                    Incluye planes activos e inactivos y ordena los resultados por ID descendente.
                    """
    )
    @ApiResponses(value = {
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
                    description = "La operación requiere el rol de administrador."
            )
    })
    @GetMapping("/by-code")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanResponse>>> findPreventivePlansByCode(
            @Parameter(
                    description = "Texto de búsqueda del código funcional.",
                    example = "PLN00041"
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
                    description = "Número de planes preventivos por página.",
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
                        preventivePlanService.getPreventivePlansByCode(page, size, code),
                        "Planes preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de plantillas preventivas según su disponibilidad para nuevas
     * asignaciones.
     *
     * @param active {@code true} para las plantillas activas; {@code false} para las inactivas
     * @param page   Número de página. La primera página es la 0.
     * @param size   número de plantillas preventivas por página
     * @return respuesta HTTP 200 con la página de plantillas
     */
    @Operation(
            summary = "Filtra planes preventivos por disponibilidad",
            description = "Devuelve una página de plantillas preventivas según estén activas o inactivas para nuevas asignaciones. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Devuelve una página de planes preventivos, que puede estar vacía."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanResponse>>> findPreventivePlansByActive(
            @Parameter(
                    description = "Disponibilidad del plan para nuevas asignaciones.",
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
                    description = "Número de planes preventivos por página.",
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
                        preventivePlanService.getPreventivePlansByActive(page, size, active),
                        "Planes preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de plantillas preventivas cuyo nombre contiene el texto indicado.
     *
     * <p>El término se elimina de espacios exteriores antes de realizar una búsqueda que no
     * distingue entre mayúsculas y minúsculas.</p>
     *
     * @param name texto de búsqueda que debe aparecer en el nombre
     * @param page Número de página. La primera página es la 0.
     * @param size número de plantillas preventivas por página
     * @return respuesta HTTP 200 con la página de plantillas coincidentes y su marca
     * temporal
     */
    @Operation(
            summary = "Filtra planes preventivos por nombre",
            description = "Devuelve una página de plantillas preventivas cuyo nombre contiene el texto indicado, sin distinguir mayúsculas de minúsculas. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Devuelve una página de planes preventivos, que puede estar vacía."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El texto de búsqueda o los parámetros de paginación no son válidos."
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
    @GetMapping("/by-name")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventivePlanResponse>>> findPreventivePlansByName(
            @Parameter(
                    description = "Texto de búsqueda que debe aparecer en el nombre del plan preventivo.",
                    example = "revisión"
            )
            @RequestParam("name")
            @NotBlank(message = "El texto de búsqueda es obligatorio.")
            @Size(
                    min = PreventiveValidationConstraints.MIN_NAME_LENGTH,
                    max = PreventiveValidationConstraints.MAX_NAME_LENGTH,
                    message = "El texto de búsqueda debe tener entre {min} y {max} caracteres."
            )
            String name,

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
                    description = "Número de planes preventivos por página.",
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
                        preventivePlanService.getPreventivePlansByName(page, size, name),
                        "Planes preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Crea una plantilla preventiva a partir de una solicitud administrativa validada.
     *
     * @param request datos de la plantilla preventiva que se desea crear
     * @return respuesta HTTP 201 con el plan preventivo creado y su URL en la cabecera {@code Location}
     */
    @Operation(
            summary = "Crea un plan preventivo",
            description = "Crea un plan con un código funcional generado automáticamente."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Devuelve el plan preventivo creado.",
                    headers = @Header(
                            name = "Location",
                            description = "URL de consulta del plan preventivo creado.",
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
            )
    })
    @PostMapping
    public ResponseEntity<ApiSuccessResponse<PreventivePlanResponse>> createPreventivePlan(
            @Valid
            @RequestBody CreatePreventivePlanRequest request
    ) {
        PreventivePlanResponse preventivePlan = preventivePlanService.createPreventivePlan(request);

        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(preventivePlan.id())
                        .toUri()
        ).body(
                ApiSuccessResponse.success(
                        preventivePlan,
                        "Plan preventivo creado correctamente."
                )
        );
    }

    /**
     * Actualiza completamente una plantilla preventiva existente.
     *
     * @param id      ID de la plantilla preventiva que se desea actualizar
     * @param request datos validados con los que actualizar la plantilla
     * @return respuesta HTTP 200 con la plantilla actualizada
     */
    @Operation(
            summary = "Actualiza un plan preventivo",
            description = "Actualiza el nombre, la descripción y la disponibilidad de la plantilla. Conserva su código funcional."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Devuelve el plan preventivo actualizado."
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
                    description = "No existe un plan preventivo con el ID indicado."
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<PreventivePlanResponse>> updatePreventivePlan(
            @Parameter(
                    description = "ID del plan preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody UpdatePreventivePlanRequest request
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventivePlanService.updatePreventivePlan(id, request),
                        "Plan preventivo actualizado correctamente."
                )
        );
    }
}
