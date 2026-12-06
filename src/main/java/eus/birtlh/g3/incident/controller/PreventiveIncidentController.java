package eus.birtlh.g3.incident.controller;

import eus.birtlh.g3.common.PaginationConstants;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.incident.IncidentService;
import eus.birtlh.g3.incident.dto.CreateIncidentRequest;
import eus.birtlh.g3.incident.dto.IncidentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Controlador REST que expone las consultas y el alta de incidencias asociadas a preventivos.
 *
 * <p>Delega en {@link IncidentService} los casos de uso de incidencias y devuelve sus resultados
 * mediante el contrato estándar {@link ApiSuccessResponse}.</p>
 */
@Tag(
        name = "Incidencias de preventivos",
        description = "Consulta y creación de incidencias detectadas durante la ejecución de mantenimientos preventivos."
)
@RestController
@RequestMapping("/api/preventives")
@RequiredArgsConstructor
public class PreventiveIncidentController {

    private final IncidentService incidentService;

    /**
     * Obtiene una página de incidencias asociadas a un preventivo.
     *
     * <p>La consulta es de solo lectura y está disponible para administradores e inspectores,
     * aunque el inspector no sea el asignado al preventivo. No concede permisos para gestionar
     * el preventivo ni sus incidencias.</p>
     *
     * @param page índice de página basado en cero
     * @param size número de incidencias por página
     * @param preventiveId identificador positivo del preventivo solicitado
     * @return respuesta HTTP 200 con la página de incidencias y su marca temporal
     */
    @Operation(
            summary = "Obtiene las incidencias de un preventivo",
            description = "Devuelve una página de incidencias asociadas al preventivo indicado. Es una consulta de solo lectura disponible para administradores e inspectores, también cuando el inspector no sea el asignado al preventivo."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencias obtenidas correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador del preventivo o los parámetros de paginación no son válidos."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "La operación requiere el rol de administrador o inspector."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe un preventivo con el identificador indicado."
            )
    })
    @GetMapping("/{preventiveId:[+-]?[0-9]+}/incidents")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findAllIncidentsByPreventiveId(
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
            int size,

            @Parameter(
                    description = "Identificador técnico del preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long preventiveId
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByPreventiveId(page, size, preventiveId),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Comunica una incidencia detectada durante la ejecución de un preventivo.
     *
     * <p>El inspector se identifica mediante el sujeto del JWT. El servicio comprueba que sea el
     * inspector asignado y que el preventivo esté en progreso. La respuesta incluye HTTP 201 y la
     * cabecera {@code Location} del recurso creado.</p>
     *
     * @param preventiveId identificador positivo del preventivo en el que se detecta la incidencia
     * @param request descripción y gravedad validadas de la incidencia
     * @param jwt token JWT del inspector autenticado
     * @return respuesta HTTP 201 con la incidencia creada, su marca temporal y su ubicación
     */
    @Operation(
            summary = "Comunica una incidencia durante un preventivo",
            description = "Crea una incidencia detectada en un preventivo en progreso asignado al inspector autenticado y devuelve su ubicación en la cabecera Location."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Incidencia creada correctamente."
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
                    description = "La operación requiere el rol de inspector o el preventivo no está asignado al inspector autenticado."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe el preventivo o el inspector autenticado."
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El preventivo no está en progreso."
            )
    })
    @PostMapping("/{preventiveId}/incidents")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> createIncident(
            @Parameter(
                    description = "Identificador técnico del preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long preventiveId,

            @Valid
            @RequestBody CreateIncidentRequest request,

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        IncidentResponse incident = incidentService.createIncident(
                preventiveId,
                request,
                jwt.getSubject()
        );

        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/api/incidents/{id}")
                        .buildAndExpand(incident.id())
                        .toUri()
        ).body(
                ApiSuccessResponse.success(
                        incident,
                        "Incidencia creada correctamente."
                )
        );
    }
}
