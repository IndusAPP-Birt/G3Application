package eus.birtlh.g3.incident.controller;

import eus.birtlh.g3.common.PaginationConstants;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.incident.IncidentService;
import eus.birtlh.g3.incident.dto.CreateIncidentRequest;
import eus.birtlh.g3.incident.dto.IncidentResponse;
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
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Permite consultar y comunicar incidencias asociadas a un preventivo.
 */
@Tag(
        name = "Incidencias de preventivos",
        description = """
                Consulta y creación de incidencias detectadas durante la ejecución
                de mantenimientos preventivos.
                """
)
@RestController
@RequestMapping("/api/preventives")
@RequiredArgsConstructor
public class PreventiveIncidentController {

    private final IncidentService incidentService;

    // TODO: Aplicar la validación común de (long) page * size y devolver HTTP 400
    //  si el desplazamiento supera Integer.MAX_VALUE.
    // TODO: Alinear el tratamiento de los ID no numéricos con OpenAPI y la regla de SecurityConfig.

    /**
     * Obtiene una página de incidencias asociadas a un preventivo.
     *
     * <p>La consulta es de solo lectura y está disponible para administradores e inspectores,
     * aunque el inspector no sea el asignado al preventivo. No concede permisos para gestionar
     * el preventivo ni sus incidencias.</p>
     *
     * @param page         número de página. La primera página es la 0.
     * @param size         número de incidencias por página
     * @param preventiveId ID del preventivo solicitado
     * @return respuesta HTTP 200 con la página de incidencias
     */
    @Operation(
            summary = "Obtiene las incidencias de un preventivo",
            description = """
                    Devuelve una página de incidencias asociadas al preventivo indicado.
                    Los administradores y los inspectores pueden consultar las incidencias de cualquier preventivo.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve una página de incidencias asociadas al preventivo, que puede estar vacía.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID del preventivo o los parámetros de paginación no son válidos."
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
                            description = "No existe un preventivo con el ID indicado."
                    )
            }
    )
    @GetMapping("/{preventiveId:[+-]?[0-9]+}/incidents")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findAllIncidentsByPreventiveId(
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
                    description = "ID del preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long preventiveId
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByPreventiveId(
                                page,
                                size,
                                preventiveId
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Comunica una incidencia detectada durante la ejecución de un preventivo.
     *
     * <p>Solo puede comunicarla el inspector asignado y el preventivo debe estar en curso.</p>
     *
     * @param preventiveId ID del preventivo en el que se detecta la incidencia
     * @param request      solicitud con la descripción y la gravedad de la incidencia
     * @param jwt          token JWT del inspector autenticado
     * @return respuesta HTTP 201 con la incidencia creada y su URL en la cabecera {@code Location}
     */
    @Operation(
            summary = "Comunica una incidencia durante un preventivo",
            description = """
                    El inspector asignado a un preventivo en progreso puede comunicar una incidencia
                    detectada durante su ejecución.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Devuelve la incidencia creada.",
                            headers = @Header(
                                    name = "Location",
                                    description = "URL de consulta de la incidencia creada.",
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
                                    La operación requiere el rol de inspector y que el preventivo
                                    esté asignado al inspector autenticado.
                                    """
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
    @PostMapping("/{preventiveId}/incidents")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> createIncident(
            @Parameter(
                    description = "ID del preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long preventiveId,

            @Valid
            @RequestBody
            CreateIncidentRequest request,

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
