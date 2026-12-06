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
 * Controlador REST que expone las operaciones HTTP sobre plantillas de planes preventivos.
 *
 * <p>Delega los casos de uso en {@link PreventivePlanService} y devuelve sus resultados mediante
 * el contrato estándar {@link ApiSuccessResponse}.</p>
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
     * @param page índice de página basado en cero
     * @param size número de plantillas preventivas por página
     * @return respuesta HTTP 200 con la página de plantillas y su marca temporal
     */
    @Operation(
            summary = "Obtiene planes preventivos paginados",
            description = "Devuelve una página de plantillas preventivas ordenada por identificador."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Planes preventivos obtenidos correctamente."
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
     * Obtiene una plantilla preventiva por su identificador.
     *
     * @param id identificador positivo de la plantilla preventiva solicitada
     * @return respuesta HTTP 200 con la plantilla y su marca temporal
     */
    @Operation(
            summary = "Obtiene un plan preventivo por identificador",
            description = "Devuelve los datos de la plantilla preventiva solicitada."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Plan preventivo obtenido correctamente."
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
                    description = "No existe un plan preventivo con el identificador indicado."
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<PreventivePlanResponse>> findPreventivePlanById(
            @Parameter(
                    description = "Identificador técnico del plan preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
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
     * Obtiene una plantilla preventiva por su código funcional único.
     *
     * @param preventivePlanCode código con el prefijo {@code PLN} seguido de siete dígitos
     * @return respuesta HTTP 200 con la plantilla y su marca temporal
     */
    @Operation(
            summary = "Obtiene un plan preventivo por código funcional",
            description = "Permite al administrador consultar una plantilla activa o inactiva por su código funcional."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Plan preventivo obtenido correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El código funcional no tiene el formato válido."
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
                    description = "No existe un plan preventivo con el código funcional indicado."
            )
    })
    @GetMapping("/by-code/{preventivePlanCode}")
    public ResponseEntity<ApiSuccessResponse<PreventivePlanResponse>> findPreventivePlanByCode(
            @Parameter(
                    description = "Prefijo PLN en mayúsculas o minúsculas seguido de siete dígitos.",
                    example = "PLN0000001"
            )
            @PathVariable
            @Pattern(
                    regexp = "(?i)PLN\\d{7}",
                    message = "El código debe tener el formato PLN seguido de siete dígitos."
            )
            String preventivePlanCode
    ) {
        return  ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventivePlanService.getPreventivePlanByCode(preventivePlanCode),
                        "Plan preventivo obtenido correctamente."
                )
        );
    }

    /**
     * Obtiene una página de plantillas preventivas según su disponibilidad para nuevas
     * asignaciones.
     *
     * @param active {@code true} para las plantillas activas; {@code false} para las inactivas
     * @param page índice de página basado en cero
     * @param size número de plantillas preventivas por página
     * @return respuesta HTTP 200 con la página de plantillas y su marca temporal
     */
    @Operation(
            summary = "Filtra planes preventivos por disponibilidad",
            description = "Devuelve una página de plantillas preventivas según estén activas o inactivas para nuevas asignaciones."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Planes preventivos obtenidos correctamente."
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
     * @param name texto parcial obligatorio con el que filtrar el nombre
     * @param page índice de página basado en cero
     * @param size número de plantillas preventivas por página
     * @return respuesta HTTP 200 con la página de plantillas coincidentes y su marca
     * temporal
     */
    @Operation(
            summary = "Filtra planes preventivos por nombre",
            description = "Devuelve una página de plantillas preventivas cuyo nombre contiene el texto indicado, sin distinguir mayúsculas de minúsculas."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Planes preventivos obtenidos correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El nombre o los parámetros de paginación no son válidos."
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
                    description = "Texto parcial por el que filtrar el nombre del plan preventivo.",
                    example = "revisión"
            )
            @RequestParam("name")
            @NotBlank(message = "El nombre es obligatorio")
            @Size(
                    min = PreventiveValidationConstraints.MIN_NAME_LENGTH,
                    max = PreventiveValidationConstraints.MAX_NAME_LENGTH,
                    message = "El nombre debe tener entre {min} y {max} caracteres."
            )
            String name,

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
     * @return respuesta HTTP 201 con la plantilla creada y la cabecera {@code Location} del
     * recurso
     */
    @Operation(
            summary = "Crea un plan preventivo",
            description = "Crea una plantilla con un código funcional generado automáticamente y devuelve su ubicación por ID en la cabecera Location."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Plan preventivo creado correctamente."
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
     * @param id identificador positivo de la plantilla preventiva que se desea actualizar
     * @param request datos validados con los que actualizar la plantilla
     * @return respuesta HTTP 200 con la plantilla actualizada y su marca temporal
     */
    @Operation(
            summary = "Actualiza un plan preventivo",
            description = "Actualiza el nombre, la descripción y la disponibilidad de la plantilla. Conserva su código funcional."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Plan preventivo actualizado correctamente."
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
                    responseCode = "404",
                    description = "No existe un plan preventivo con el identificador indicado."
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<PreventivePlanResponse>> updatePreventivePlan(
            @Parameter(
                    description = "Identificador técnico del plan preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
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
