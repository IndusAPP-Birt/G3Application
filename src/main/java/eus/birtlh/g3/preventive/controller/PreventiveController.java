package eus.birtlh.g3.preventive.controller;

import eus.birtlh.g3.common.PaginationConstants;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.preventive.PreventiveService;
import eus.birtlh.g3.preventive.PreventiveStatus;
import eus.birtlh.g3.preventive.dto.execution.AssignInspectorToPreventiveRequest;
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
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controlador REST que expone las operaciones HTTP sobre ejecuciones preventivas.
 *
 * <p>Delega los casos de uso en {@link PreventiveService} y devuelve sus resultados mediante el
 * contrato estándar {@link ApiSuccessResponse}.</p>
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

    /**
     * Obtiene los estados de ejecución disponibles para su selección en la API.
     *
     * @return respuesta HTTP 200 con las opciones de catálogo de estados y su marca temporal
     */
    @Operation(
            summary = "Obtiene los estados de preventivos",
            description = "Devuelve el catálogo de estados disponibles para las ejecuciones preventivas."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Estados de preventivos obtenidos correctamente."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "La operación requiere el rol de administrador o inspector."
            )
    })
    @GetMapping("/statuses")
    public ResponseEntity<ApiSuccessResponse<List<CatalogOptionResponse>>> getAllStatuses() {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventiveService.getAllStatuses(),
                        "Estados de preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos registrados.
     *
     * @param page índice de página basado en cero
     * @param size número de preventivos por página
     * @return respuesta HTTP 200 con la página de preventivos y su marca temporal
     */
    @Operation(
            summary = "Obtiene preventivos paginados",
            description = "Devuelve una página de ejecuciones preventivas ordenada por identificador."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Preventivos obtenidos correctamente."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findAllPreventives(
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
                    description = "Número de preventivos por página.",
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
                        preventiveService.getAllPreventives(page, size),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene un preventivo por su identificador.
     *
     * @param id identificador positivo del preventivo solicitado
     * @return respuesta HTTP 200 con el preventivo y su marca temporal
     */
    @Operation(
            summary = "Obtiene un preventivo por identificador",
            description = "Devuelve los datos de la ejecución preventiva solicitada."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Preventivo obtenido correctamente."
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
                    description = "No existe un preventivo con el identificador indicado."
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<PreventiveResponse>> findPreventiveById(
            @Parameter(
                    description = "Identificador técnico del preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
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
     * Obtiene una ejecución preventiva por su código funcional.
     *
     * @param preventiveCode código con el prefijo {@code PRV} seguido de siete dígitos
     * @return respuesta HTTP 200 con el preventivo y su marca temporal
     */
    @Operation(
            summary = "Obtiene un preventivo por código funcional",
            description = "Permite al administrador consultar una ejecución preventiva por su código en cualquier estado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Preventivo obtenido correctamente."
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
                    description = "No existe un preventivo con el código funcional indicado."
            )
    })
    @GetMapping("/by-code/{preventiveCode}")
    public ResponseEntity<ApiSuccessResponse<PreventiveResponse>> findPreventiveByCode(
            @Parameter(
                    description = "Prefijo PRV en mayúsculas o minúsculas seguido de siete dígitos.",
                    example = "PRV0000001"
            )
            @PathVariable
            @Pattern(
                    regexp = "(?i)PRV\\d{7}",
                    message = "El código debe tener el formato PRV seguido de siete dígitos."
            )
            String preventiveCode
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventiveService.getPreventiveByCode(preventiveCode),
                        "Preventivo obtenido correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos asociados a una plantilla preventiva.
     *
     * @param preventivePlanId identificador positivo de la plantilla preventiva con la que filtrar
     * @param page índice de página basado en cero
     * @param size número de preventivos por página
     * @return respuesta HTTP 200 con la página de preventivos y su marca temporal
     */
    @Operation(
            summary = "Filtra preventivos por plantilla",
            description = "Devuelve una página de preventivos asociados a la plantilla preventiva indicada."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Preventivos obtenidos correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador de plantilla o los parámetros de paginación no son válidos."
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
    @GetMapping("/by-plan/{preventivePlanId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findPreventivesByPreventivePlanId(
            @Parameter(
                    description = "Identificador técnico de la plantilla preventiva.",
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
                        preventiveService.getPreventivesByPreventivePlanId(page, size, preventivePlanId),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos según su estado.
     *
     * @param status estado obligatorio con el que filtrar los preventivos
     * @param page índice de página basado en cero
     * @param size número de preventivos por página
     * @return respuesta HTTP 200 con la página de preventivos y su marca temporal
     */
    @Operation(
            summary = "Filtra preventivos por estado",
            description = "Devuelve una página de preventivos que se encuentran en el estado indicado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Preventivos obtenidos correctamente."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findPreventivesByStatus(
            @Parameter(
                    description = "Estado de ejecución por el que filtrar.",
                    example = "PENDING"
            )
            @RequestParam("status")
            PreventiveStatus status,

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
                        preventiveService.getPreventivesByStatus(page, size, status),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos asignados a un inspector.
     *
     * @param inspectorId identificador positivo del inspector con el que filtrar
     * @param page índice de página basado en cero
     * @param size número de preventivos por página
     * @return respuesta HTTP 200 con la página de preventivos y su marca temporal
     */
    @Operation(
            summary = "Filtra preventivos por inspector asignado",
            description = "Devuelve una página de preventivos asignados al inspector indicado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Preventivos obtenidos correctamente."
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
    @GetMapping("/by-inspector/{inspectorId}")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findPreventivesByAssignedInspectorId(
            @Parameter(
                    description = "Identificador técnico del inspector asignado.",
                    example = "2"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long inspectorId,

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
                        preventiveService.getPreventivesByAssignedInspectorId(page, size, inspectorId),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos asignados al inspector autenticado.
     *
     * <p>El inspector se identifica a partir del sujeto del token JWT, sin admitir un
     * identificador de inspector en la petición.</p>
     *
     * @param page índice de página basado en cero
     * @param size número de preventivos por página
     * @param jwt token del inspector autenticado
     * @return respuesta HTTP 200 con la página de preventivos del inspector y su marca temporal
     */
    @Operation(
            summary = "Obtiene mis preventivos asignados",
            description = "Devuelve una página de preventivos asignados al inspector autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Preventivos obtenidos correctamente."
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
    @GetMapping("/me")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findPreventivesByAuthenticatedAssignedInspector(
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
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventiveService.getPreventivesByAuthenticatedAssignedInspector(
                                page,
                                size,
                                jwt.getSubject()
                        ),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de preventivos asignados por el administrador autenticado.
     *
     * <p>El administrador se identifica a partir del sujeto del token JWT, sin admitir un
     * identificador de administrador en la petición.</p>
     *
     * @param page índice de página basado en cero
     * @param size número de preventivos por página
     * @param jwt token del administrador autenticado
     * @return respuesta HTTP 200 con la página de preventivos asignados por el administrador y su
     *         marca temporal
     */
    @Operation(
            summary = "Obtiene los preventivos asignados por mí",
            description = "Devuelve una página de preventivos cuya asignación vigente fue realizada por el administrador autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Preventivos obtenidos correctamente."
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
    @GetMapping("/assigned-by-me")
    public ResponseEntity<ApiSuccessResponse<PageResponse<PreventiveResponse>>> findPreventivesAssignedByAuthenticatedAdministrator(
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
             * Obtiene una página de preventivos cuya fecha prevista está comprendida en un rango
             * inclusivo.
             *
             * @param from fecha inicial del rango, incluida, en formato ISO-8601 ({@code yyyy-MM-dd})
             * @param to fecha final del rango, incluida, en formato ISO-8601 ({@code yyyy-MM-dd})
             * @param page índice de página basado en cero
             * @param size número de preventivos por página
             * @return respuesta HTTP 200 con la página de preventivos y su marca temporal
             */
    @Operation(
            summary = "Filtra preventivos por fecha prevista",
            description = "Devuelve una página de preventivos cuya fecha prevista está incluida en el rango indicado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Preventivos obtenidos correctamente."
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
    })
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
                                page, size, from, to
                        ),
                        "Preventivos obtenidos correctamente."
                )
        );
    }

    /**
     * Asigna un inspector habilitado a un preventivo pendiente o cambia el responsable
     * de un preventivo asignado o en curso.
     *
     * @param id identificador positivo del preventivo al que se asignará el inspector
     * @param request identificador validado del inspector que recibirá la asignación
     * @return respuesta HTTP 200 con el preventivo actualizado y su marca temporal
     */
    @Operation(
            summary = "Asigna o reasigna el inspector de un preventivo",
            description = "En PENDING, asignar un inspector habilitado cambia el estado a ASSIGNED. "
                    + "En ASSIGNED o IN_PROGRESS, la reasignación conserva el estado, el trabajo, la fecha "
                    + "de inicio y las incidencias vinculadas. Repetir la petición con el inspector "
                    + "vigente habilitado conserva los datos y evita una segunda notificación."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Preventivo con la asignación vigente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador, la solicitud o el inspector indicado no son válidos, o el inspector está deshabilitado."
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
    })
    @PutMapping("/{id}/assignment")
    public ResponseEntity<ApiSuccessResponse<PreventiveResponse>> assignInspectorToPreventive(
            @Parameter(
                    description = "Identificador técnico del preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody AssignInspectorToPreventiveRequest request,

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventiveService.assignInspectorToPreventive(id, request, jwt.getSubject()),
                        "Inspector asignado correctamente."
                )
        );
    }

    /**
     * Inicia un preventivo que ya tiene un inspector asignado.
     *
     * @param id identificador positivo del preventivo que se desea iniciar
     * @param jwt token del inspector autenticado que solicita el inicio
     * @return respuesta HTTP 200 con el preventivo iniciado y su marca temporal
     */
    @Operation(
            summary = "Inicia un preventivo asignado",
            description = "Inicia la ejecución de un preventivo asignado al inspector autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Preventivo iniciado correctamente."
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
                    description = "La operación requiere el rol de inspector o el preventivo no está asignado al inspector autenticado."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe el preventivo o el inspector autenticado."
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El preventivo no está en estado asignado."
            )
    })
    @PutMapping("/{id}/start")
    public ResponseEntity<ApiSuccessResponse<PreventiveResponse>> startPreventive(
            @Parameter(
                    description = "Identificador técnico del preventivo.",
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
                        preventiveService.startPreventive(id, jwt.getSubject()),
                        "Preventivo iniciado correctamente."
                )
        );
    }

    /**
     * Registra o corrige el trabajo realizado en un preventivo en curso.
     *
     * @param id identificador positivo del preventivo en el que se registra el trabajo
     * @param request informe de trabajo validado que se desea registrar
     * @param jwt token del inspector autenticado que registra el trabajo
     * @return respuesta HTTP 200 con el preventivo actualizado y su marca temporal
     */
    @Operation(
            summary = "Registra el trabajo realizado en un preventivo",
            description = "Registra o corrige el informe de trabajo de un preventivo en curso asignado al inspector autenticado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Trabajo registrado correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador o el informe de trabajo no son válidos."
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
                    description = "El preventivo no está en curso."
            )
    })
    @PutMapping("/{id}/work-performed")
    public ResponseEntity<ApiSuccessResponse<PreventiveResponse>> recordWorkPerformed(
            @Parameter(
                    description = "Identificador técnico del preventivo.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody RecordPreventiveWorkRequest request,

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        preventiveService.recordWorkPerformed(id,  request, jwt.getSubject()),
                        "Trabajo registrado correctamente."
                )
        );
    }

    /**
     * Completa un preventivo en curso que tiene trabajo registrado.
     *
     * @param id identificador positivo del preventivo que se desea completar
     * @param jwt token del inspector autenticado que solicita la finalización
     * @return respuesta HTTP 200 con el preventivo completado y su marca temporal
     */
    @Operation(
            summary = "Completa un preventivo en curso",
            description = "Completa un preventivo en curso asignado al inspector autenticado, siempre que tenga trabajo registrado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Preventivo completado correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador no es válido o no se ha registrado trabajo realizado."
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
                    description = "El preventivo no está en curso."
            )
    })
    @PutMapping("/{id}/completion")
    public ResponseEntity<ApiSuccessResponse<PreventiveResponse>> completePreventive(
            @Parameter(
                    description = "Identificador técnico del preventivo.",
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
                        preventiveService.completePreventive(id, jwt.getSubject()),
                        "Preventivo completado correctamente."
                )
        );
    }
}
