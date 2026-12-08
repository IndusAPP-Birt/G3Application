package eus.birtlh.g3.incident.controller;

import eus.birtlh.g3.common.PaginationConstants;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.incident.IncidentService;
import eus.birtlh.g3.incident.IncidentSeverity;
import eus.birtlh.g3.incident.IncidentStatus;
import eus.birtlh.g3.incident.dto.*;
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
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

/**
 * Controlador REST que expone las consultas y operaciones del ciclo de trabajo de incidencias.
 *
 * <p>Delega los casos de uso en {@link IncidentService} y devuelve sus resultados mediante el
 * contrato estándar {@link ApiSuccessResponse}.</p>
 */
@Tag(
        name = "Incidencias",
        description = "Consulta y gestión del ciclo de trabajo de las incidencias de mantenimiento."
)
@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;

    /**
     * Obtiene los niveles de gravedad disponibles para su selección en la API.
     *
     * @return respuesta HTTP 200 con las opciones de catálogo de gravedad y su marca temporal
     */
    @Operation(
            summary = "Obtiene los niveles de gravedad de incidencias",
            description = "Devuelve el catálogo de niveles de gravedad disponibles para las incidencias."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Niveles de gravedad obtenidos correctamente."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "La operación requiere un rol autorizado."
            )
    })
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
     * @return respuesta HTTP 200 con las opciones de catálogo de estados y su marca temporal
     */
    @Operation(
            summary = "Obtiene los estados de incidencias",
            description = "Devuelve el catálogo de estados disponibles para las incidencias."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Estados de incidencias obtenidos correctamente."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "La operación requiere un rol autorizado."
            )
    })
    @GetMapping("/statuses")
    public ResponseEntity<ApiSuccessResponse<List<CatalogOptionResponse>>> listAllStatuses() {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getAllStatuses(),
                        "Estados obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de incidencias registradas.
     *
     * @param page índice de página basado en cero
     * @param size número de incidencias por página
     * @return respuesta HTTP 200 con la página de incidencias y su marca temporal
     */
    @Operation(
            summary = "Obtiene incidencias paginadas",
            description = "Devuelve una página de incidencias ordenada por identificador."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencias obtenidas correctamente."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findAllIncidents(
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
            int size
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getAllIncidents(page, size),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene el detalle de una incidencia por su identificador.
     *
     * <p>La respuesta incluye las actuaciones de trabajo registradas en orden cronológico. Puede
     * consultarla administración, el inspector que la comunicó, el responsable vigente o el
     * técnico asignado.</p>
     *
     * @param id identificador positivo de la incidencia solicitada
     * @param jwt token JWT del usuario autenticado
     * @return respuesta HTTP 200 con el detalle de la incidencia y su marca temporal
     */
    @Operation(
            summary = "Obtiene el detalle de una incidencia",
            description = "Devuelve la incidencia solicitada con sus actuaciones de trabajo en orden cronológico. "
                    + "Pueden consultarla administración, el inspector que la comunicó, el responsable vigente y el técnico asignado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencia obtenida correctamente."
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
                    description = "El usuario autenticado no puede consultar esta incidencia."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe una incidencia con el identificador indicado."
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<IncidentDetailResponse>> findIncidentById(
            @Parameter(
                    description = "Identificador técnico de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentById(id, jwt.getSubject()),
                        "Incidencia obtenida correctamente."
                )
        );
    }

    /**
     * Obtiene el detalle de una incidencia por su código de negocio.
     *
     * <p>La respuesta incluye las actuaciones de trabajo registradas en orden cronológico. Puede
     * consultarla administración, el inspector que la comunicó, el responsable vigente o el
     * técnico asignado.
     * El código admite mayúsculas o minúsculas y se normaliza en el servicio.</p>
     *
     * @param incidentCode código de negocio con el formato {@code INC} seguido de siete dígitos
     * @param jwt          token JWT del usuario autenticado
     * @return respuesta HTTP 200 con el detalle de la incidencia y su marca temporal
     */
    @Operation(
            summary = "Obtiene una incidencia por código",
            description = "Devuelve el detalle de una incidencia y sus actuaciones a partir de su código de negocio. "
                    + "Pueden consultarla administración, el inspector que la comunicó, el responsable vigente y el técnico asignado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencia obtenida correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El código de incidencia no tiene el formato válido."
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
                    description = "No existe una incidencia con el código indicado."
            )
    })
    @GetMapping("/by-code/{incidentCode}")
    public ResponseEntity<ApiSuccessResponse<IncidentDetailResponse>> findIncidentByCode(
            @Parameter(
                    description = "Código de negocio de la incidencia: INC seguido de siete dígitos.",
                    example = "INC0004323"
            )
            @PathVariable
            @Pattern(
                    regexp = "(?i)INC\\d{7}",
                    message = "El código debe tener el formato INC seguido de siete dígitos."
            )
            String incidentCode,

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentByCode(incidentCode, jwt.getSubject()),
                        "Incidencia obtenida correctamente."
                )
        );
    }

    /**
     * Obtiene una actuación desde la URL devuelta en {@code Location} con los permisos
     * de lectura de la incidencia.
     *
     * @param id identificador positivo de la incidencia
     * @param actionId identificador positivo de la actuación dentro de la incidencia
     * @param jwt token JWT del usuario autenticado
     * @return respuesta HTTP 200 con la actuación solicitada y su marca temporal
     */
    @Operation(
            summary = "Obtiene una actuación por identificador",
            description = "Consulta una actuación de la incidencia indicada. Disponible para administración, " +
                    "el inspector que comunicó la incidencia, el responsable vigente y el técnico asignado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Actuación obtenida correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Los identificadores deben ser enteros positivos."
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
    })
    @GetMapping("/{id}/actions/{actionId}")
    public ResponseEntity<ApiSuccessResponse<IncidentActionResponse>> findIncidentActionById(
            @Parameter(description = "Identificador técnico de la incidencia.", example = "1")
            @PathVariable
            @Positive(message = "El identificador de la incidencia debe ser mayor que cero.")
            Long id,

            @Parameter(description = "Identificador técnico de la actuación.", example = "1")
            @PathVariable
            @Positive(message = "El identificador de la actuación debe ser mayor que cero.")
            Long actionId,

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentActionById(id, actionId, jwt.getSubject()),
                        "Actuación obtenida correctamente."
                )
        );
    }

    /**
     * Obtiene una actuación por su código funcional con los permisos de lectura de su incidencia.
     *
     * @param incidentActionCode código con el prefijo {@code ACT} seguido de siete dígitos
     * @param jwt token JWT del usuario autenticado
     * @return respuesta HTTP 200 con la actuación solicitada y su marca temporal
     */
    @Operation(
            summary = "Obtiene una actuación por código funcional",
            description = "Consulta una actuación por su código único. Disponible para administración, " +
                    "el inspector que comunicó la incidencia, el responsable vigente y el técnico asignado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Actuación obtenida correctamente."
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
                    description = "El usuario autenticado no puede consultar esta incidencia."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe una actuación con el código indicado o no existe el usuario autenticado."
            )
    })
    @GetMapping("/actions/by-code/{incidentActionCode}")
    public ResponseEntity<ApiSuccessResponse<IncidentActionResponse>> findIncidentActionByCode(
            @Parameter(
                    description = "Prefijo ACT en mayúsculas o minúsculas seguido de siete dígitos.",
                    example = "ACT0000001"
            )
            @PathVariable
            @Pattern(
                    regexp = "(?i)ACT\\d{7}",
                    message = "El código debe tener el formato ACT seguido de siete dígitos."
            )
            String incidentActionCode,

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentActionByCode(incidentActionCode, jwt.getSubject()),
                        "Actuación obtenida correctamente."
                )
        );
    }

    /**
     * Obtiene una página de incidencias asignadas al técnico autenticado.
     *
     * <p>El correo del técnico se obtiene del sujeto del JWT, por lo que la petición no admite un
     * identificador de técnico modificable por el cliente.</p>
     *
     * @param page índice de página basado en cero
     * @param size número de incidencias por página
     * @param jwt token JWT del técnico autenticado
     * @return respuesta HTTP 200 con la página de incidencias y su marca temporal
     */
    @Operation(
            summary = "Obtiene mis incidencias asignadas",
            description = "Devuelve una página de incidencias asignadas al técnico de mantenimiento autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencias obtenidas correctamente."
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
    })
    @GetMapping("/me")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByAssignedTechnicianEmail(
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
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByAssignedTechnicianEmail(
                                page,
                                size,
                                jwt.getSubject()
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de incidencias asignadas a un técnico concreto.
     *
     * @param page índice de página basado en cero
     * @param size número de incidencias por página
     * @param technicianId identificador positivo del técnico asignado a las incidencias
     * @return respuesta HTTP 200 con la página de incidencias y su marca temporal
     */
    @Operation(
            summary = "Filtra incidencias por técnico asignado",
            description = "Devuelve una página de incidencias asignadas al técnico de mantenimiento indicado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencias obtenidas correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador del técnico o los parámetros de paginación no son válidos."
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
    @GetMapping("/by-technician/{technicianId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByAssignedTechnicianId(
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
                    description = "Identificador técnico del técnico de mantenimiento asignado.",
                    example = "3"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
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
     * Obtiene una página de incidencias comunicadas por el inspector autenticado.
     *
     * <p>El correo del inspector se obtiene del sujeto del JWT, por lo que la petición no admite
     * un identificador de inspector modificable por el cliente.</p>
     *
     * @param page índice de página basado en cero
     * @param size número de incidencias por página
     * @param jwt token JWT del inspector autenticado
     * @return respuesta HTTP 200 con la página de incidencias y su marca temporal
     */
    @Operation(
            summary = "Obtiene las incidencias comunicadas por mí",
            description = "Devuelve una página de incidencias comunicadas por el inspector autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencias obtenidas correctamente."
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
    })
    @GetMapping("/reported-by-me")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByReportedByInspectorEmail(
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
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.getIncidentsByReportedByInspectorEmail(
                                page,
                                size,
                                jwt.getSubject()
                        ),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de incidencias comunicadas por un inspector concreto.
     *
     * @param page índice de página basado en cero
     * @param size número de incidencias por página
     * @param inspectorId identificador positivo del inspector que comunicó las incidencias
     * @return respuesta HTTP 200 con la página de incidencias y su marca temporal
     */
    @Operation(
            summary = "Filtra incidencias por inspector comunicante",
            description = "Devuelve una página de incidencias comunicadas por el inspector indicado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencias obtenidas correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador del inspector o los parámetros de paginación no son válidos."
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
    @GetMapping("/by-reporter/{inspectorId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByReportedByInspectorId(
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
                    description = "Identificador técnico del inspector que comunicó las incidencias.",
                    example = "2"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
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

    /**
     * Obtiene una página de incidencias filtradas por estado.
     *
     * @param status estado por el que se filtran las incidencias
     * @param page   índice de página basado en cero
     * @param size   número de incidencias por página
     * @return respuesta HTTP 200 con la página de incidencias y su marca temporal
     */
    @Operation(
            summary = "Filtra incidencias por estado",
            description = "Devuelve una página de incidencias que se encuentran en el estado indicado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencias obtenidas correctamente."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByStatus(
            @Parameter(
                    description = "Estado de la incidencia por el que filtrar.",
                    example = "OPEN"
            )
            @RequestParam("status")
            IncidentStatus status,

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
                        incidentService.getIncidentsByStatus(page, size, status),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de incidencias filtradas por gravedad.
     *
     * @param severity nivel de gravedad por el que se filtran las incidencias
     * @param page índice de página basado en cero
     * @param size número de incidencias por página
     * @return respuesta HTTP 200 con la página de incidencias y su marca temporal
     */
    @Operation(
            summary = "Filtra incidencias por gravedad",
            description = "Devuelve una página de incidencias con el nivel de gravedad indicado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencias obtenidas correctamente."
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
    })
    @GetMapping("/by-severity")
    public  ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsBySeverity(
            @Parameter(
                    description = "Nivel de gravedad por el que filtrar.",
                    example = "HIGH"
            )
            @RequestParam("severity")
            IncidentSeverity severity,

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
                        incidentService.getIncidentsBySeverity(page, size, severity),
                        "Incidencias obtenidas correctamente."
                )
        );
    }

    /**
     * Asigna un técnico de mantenimiento a una incidencia abierta o cambia el técnico de una
     * incidencia asignada o en curso.
     *
     * <p>El inspector se identifica mediante el sujeto del JWT. El servicio comprueba que sea
     * el responsable de la incidencia y que el técnico seleccionado esté habilitado.</p>
     *
     * @param id identificador positivo de la incidencia que se asigna
     * @param request identificador validado del técnico de mantenimiento
     * @param jwt token JWT del inspector autenticado
     * @return respuesta HTTP 200 con la incidencia actualizada y su marca temporal
     */
    @Operation(
            summary = "Asigna o reasigna el técnico de una incidencia",
            description = "El inspector responsable puede asignar un técnico habilitado en OPEN "
                    + "o cambiarlo en ASSIGNED o IN_PROGRESS. La reasignación conserva el estado, "
                    + "la fecha de inicio, las actuaciones y sus autores."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencia con el técnico vigente. Repetir la petición con el mismo técnico habilitado conserva las fechas y evita avisos duplicados."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Identificador o solicitud inválidos, usuario sin rol de técnico de mantenimiento o técnico deshabilitado."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "La operación requiere que el inspector autenticado sea el responsable de la incidencia."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe la incidencia, el técnico o el inspector autenticado."
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "La incidencia está resuelta o cerrada."
            )
    })
    @PutMapping("/{id}/assignment")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> assignMaintenanceTechnicianToIncident(
            @Parameter(
                    description = "Identificador técnico de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody AssignMaintenanceTechnicianToIncidentRequest request,

            @AuthenticationPrincipal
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
     * @param id identificador de la incidencia
     * @param request identificador validado del inspector entrante
     * @param jwt token JWT del administrador autenticado
     * @return respuesta HTTP 200 con la incidencia y su inspector responsable vigente
     */
    @Operation(
            summary = "Cambia el inspector responsable de una incidencia",
            description = "Un administrador puede transferir la gestión a un inspector habilitado. "
                    + "La incidencia conserva al inspector que la comunicó. "
                    + "Solicitar el inspector vigente conserva la asignación y evita otro aviso."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Incidencia con el inspector responsable vigente."),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida o inspector sin el rol requerido o deshabilitado."),
            @ApiResponse(responseCode = "401", description = "No se ha proporcionado un JWT válido."),
            @ApiResponse(responseCode = "403", description = "La operación requiere el rol de administrador."),
            @ApiResponse(responseCode = "404", description = "No existe la incidencia, el inspector o el administrador autenticado."),
            @ApiResponse(responseCode = "409", description = "La incidencia está cerrada.")
    })
    @PutMapping("/{id}/responsible-inspector")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> reassignResponsibleInspector(
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody ReassignResponsibleInspectorRequest request,

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.reassignResponsibleInspector(id, request.inspectorId(), jwt.getSubject()),
                        "Inspector responsable registrado correctamente."
                )
        );
    }

    /**
     * Inicia la reparación de una incidencia asignada.
     *
     * <p>El técnico de mantenimiento se identifica mediante el sujeto del JWT. El servicio
     * comprueba que sea el técnico actualmente asignado a la incidencia.</p>
     *
     * @param id identificador positivo de la incidencia que se inicia
     * @param jwt token JWT del técnico de mantenimiento autenticado
     * @return respuesta HTTP 200 con la incidencia iniciada y su marca temporal
     */
    @Operation(
            summary = "Inicia una incidencia asignada",
            description = "Inicia la reparación de una incidencia asignada al técnico de mantenimiento autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencia iniciada correctamente."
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
                    description = "La operación requiere el rol de técnico de mantenimiento o la incidencia no está asignada al técnico autenticado."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe la incidencia o el técnico autenticado."
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "La incidencia no está en estado asignado."
            )
    })
    @PutMapping("/{id}/start")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> startIncident(
            @Parameter(
                    description = "Identificador técnico de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.startIncident(id, jwt.getSubject()),
                        "Incidencia iniciada correctamente."
                )
        );
    }

    /**
     * Registra una actuación realizada durante la reparación de una incidencia.
     *
     * <p>El técnico de mantenimiento se identifica mediante el sujeto del JWT. El servicio
     * comprueba que sea el técnico asignado y que la incidencia esté en progreso. La respuesta
     * incluye HTTP 201, el código funcional generado y la cabecera {@code Location} para
     * consultar la actuación por ID.</p>
     *
     * @param id identificador positivo de la incidencia sobre la que se registra el trabajo
     * @param request descripción validada del trabajo realizado
     * @param jwt token JWT del técnico de mantenimiento autenticado
     * @return respuesta HTTP 201 con la actuación creada, su marca temporal y su ubicación
     */
    @Operation(
            summary = "Registra una actuación en una incidencia",
            description = "Registra el trabajo del técnico asignado en una incidencia en progreso. Devuelve la " +
                    "actuación con su código funcional y la URL de consulta por ID en la cabecera Location."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Actuación registrada correctamente.",
                    headers = @Header(
                            name = "Location",
                            description = "URL de consulta de la actuación creada dentro de su incidencia.",
                            schema = @Schema(type = "string", format = "uri")
                    )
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
                    description = "La operación requiere el rol de técnico de mantenimiento o la incidencia no está asignada al técnico autenticado."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe la incidencia o el técnico autenticado."
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "La incidencia no está en progreso."
            )
    })
    @PostMapping("/{id}/actions")
    public ResponseEntity<ApiSuccessResponse<IncidentActionResponse>> recordWorkPerformed(
            @Parameter(
                    description = "Identificador técnico de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody RecordIncidentActionRequest request,

            @AuthenticationPrincipal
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
                        "Trabajo registrado correctamente."
                )
        );
    }

    /**
     * Marca como resuelta una incidencia cuya reparación ha finalizado.
     *
     * <p>El técnico de mantenimiento se identifica mediante el sujeto del JWT. El servicio
     * comprueba que sea el técnico asignado, que la incidencia esté en progreso y que exista al
     * menos una actuación registrada.</p>
     *
     * @param id identificador positivo de la incidencia que se resuelve
     * @param jwt token JWT del técnico de mantenimiento autenticado
     * @return respuesta HTTP 200 con la incidencia resuelta y su marca temporal
     */
    @Operation(
            summary = "Resuelve una incidencia",
            description = "Marca como resuelta una incidencia en progreso asignada al técnico autenticado, siempre que tenga al menos una actuación registrada."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencia resuelta correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador no es válido o no se ha registrado ninguna actuación."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "La operación requiere el rol de técnico de mantenimiento o la incidencia no está asignada al técnico autenticado."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe la incidencia o el técnico autenticado."
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "La incidencia no está en progreso."
            )
    })
    @PutMapping("/{id}/resolve")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> resolveIncident(
            @Parameter(
                    description = "Identificador técnico de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.resolveIncident(id, jwt.getSubject()),
                        "Incidencia resuelta correctamente."
                )
        );
    }

    /**
     * Cierra una incidencia resuelta a petición de su inspector responsable.
     *
     * <p>El inspector se identifica mediante el sujeto del JWT. El servicio comprueba que sea
     * el responsable de la incidencia y que esta se encuentre resuelta.</p>
     *
     * @param id identificador positivo de la incidencia que se cierra
     * @param jwt token JWT del inspector autenticado
     * @return respuesta HTTP 200 con la incidencia cerrada y su marca temporal
     */
    @Operation(
            summary = "Cierra una incidencia resuelta",
            description = "Cierra una incidencia resuelta cuando lo solicita el inspector responsable."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Incidencia cerrada correctamente."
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
                    description = "La operación requiere que el inspector autenticado sea el responsable de la incidencia."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe la incidencia o el inspector autenticado."
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "La incidencia no está resuelta."
            )
    })
    @PutMapping("/{id}/close")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> closeIncident(
            @Parameter(
                    description = "Identificador técnico de la incidencia.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        incidentService.closeIncident(id, jwt.getSubject()),
                        "Incidencia cerrada correctamente."
                )
        );
    }
}
