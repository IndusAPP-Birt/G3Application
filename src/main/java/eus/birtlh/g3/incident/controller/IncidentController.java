package eus.birtlh.g3.incident.controller;

import eus.birtlh.g3.common.PaginationConstants;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.incident.IncidentService;
import eus.birtlh.g3.incident.IncidentSeverity;
import eus.birtlh.g3.incident.IncidentStatus;
import eus.birtlh.g3.incident.dto.*;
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
    @GetMapping
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findAllIncidents(
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE)
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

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
     * consultarla administración, el inspector que comunicó la incidencia o el técnico asignado.</p>
     *
     * @param id identificador positivo de la incidencia solicitada
     * @param jwt token JWT del usuario autenticado
     * @return respuesta HTTP 200 con el detalle de la incidencia y su marca temporal
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<IncidentDetailResponse>> findIncidentById(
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
     * consultarla administración, el inspector que comunicó la incidencia o el técnico asignado.
     * El código admite mayúsculas o minúsculas y se normaliza en el servicio.</p>
     *
     * @param incidentCode código de negocio con el formato {@code INC} seguido de siete dígitos
     * @param jwt token JWT del usuario autenticado
     * @return respuesta HTTP 200 con el detalle de la incidencia y su marca temporal
     */
    @GetMapping("/by-code/{incidentCode}")
    public ResponseEntity<ApiSuccessResponse<IncidentDetailResponse>> findIncidentByCode(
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
    @GetMapping("/me")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByAssignedTechnicianEmail(
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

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
    @GetMapping("/by-technician/{technicianId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByAssignedTechnicianId(
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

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
    @GetMapping("/reported-by-me")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByReportedByInspectorEmail(
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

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
    @GetMapping("/by-reporter/{inspectorId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByReportedByInspectorId(
            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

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
     * @param page índice de página basado en cero
     * @param size número de incidencias por página
     * @return respuesta HTTP 200 con la página de incidencias y su marca temporal
     */
    @GetMapping("/by-status")
    public  ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsByStatus(
            IncidentStatus status,

            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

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
    @GetMapping("/by-severity")
    public  ResponseEntity<ApiSuccessResponse<PageResponse<IncidentResponse>>> findIncidentsBySeverity(
            @RequestParam("severity")
            IncidentSeverity severity,

            @RequestParam(
                    name = "page",
                    defaultValue = PaginationConstants.DEFAULT_PAGE_VALUE
            )
            @Min(
                    value = PaginationConstants.MIN_PAGE,
                    message = "La página debe ser {value} o mayor."
            )
            int page,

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
     * Asigna una incidencia abierta a un técnico de mantenimiento.
     *
     * <p>El inspector se identifica mediante el sujeto del JWT. El servicio comprueba que sea
     * quien comunicó la incidencia y que el técnico seleccionado esté habilitado.</p>
     *
     * @param id identificador positivo de la incidencia que se asigna
     * @param request identificador validado del técnico de mantenimiento
     * @param jwt token JWT del inspector autenticado
     * @return respuesta HTTP 200 con la incidencia actualizada y su marca temporal
     */
    @PutMapping("/{id}/assignment")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> assignMaintenanceTechnicianToIncident(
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
     * Inicia la reparación de una incidencia asignada.
     *
     * <p>El técnico de mantenimiento se identifica mediante el sujeto del JWT. El servicio
     * comprueba que sea el técnico actualmente asignado a la incidencia.</p>
     *
     * @param id identificador positivo de la incidencia que se inicia
     * @param jwt token JWT del técnico de mantenimiento autenticado
     * @return respuesta HTTP 200 con la incidencia iniciada y su marca temporal
     */
    @PutMapping("/{id}/start")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> startIncident(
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
     * incluye HTTP 201 y la cabecera {@code Location} de la actuación creada.</p>
     *
     * @param id identificador positivo de la incidencia sobre la que se registra el trabajo
     * @param request descripción validada del trabajo realizado
     * @param jwt token JWT del técnico de mantenimiento autenticado
     * @return respuesta HTTP 201 con la actuación creada, su marca temporal y su ubicación
     */
    @PostMapping("/{id}/actions")
    public ResponseEntity<ApiSuccessResponse<IncidentActionResponse>> recordWorkPerformed(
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
    @PutMapping("/{id}/resolve")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> resolveIncident(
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
     * Cierra una incidencia resuelta tras la validación del inspector que la comunicó.
     *
     * <p>El inspector se identifica mediante el sujeto del JWT. El servicio comprueba que sea
     * quien comunicó la incidencia y que esta se encuentre resuelta.</p>
     *
     * @param id identificador positivo de la incidencia que se cierra
     * @param jwt token JWT del inspector autenticado
     * @return respuesta HTTP 200 con la incidencia cerrada y su marca temporal
     */
    @PutMapping("/{id}/close")
    public ResponseEntity<ApiSuccessResponse<IncidentResponse>> closeIncident(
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
