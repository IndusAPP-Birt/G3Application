package eus.birtlh.g3.machine.controller;

import eus.birtlh.g3.common.PaginationConstants;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.machine.MachineService;
import eus.birtlh.g3.machine.MachineStatus;
import eus.birtlh.g3.machine.MachineValidationConstraints;
import eus.birtlh.g3.machine.dto.CreateMachineRequest;
import eus.birtlh.g3.machine.dto.UpdateAssetCodeRequest;
import eus.birtlh.g3.machine.dto.UpdateMachineRequest;
import eus.birtlh.g3.machine.dto.MachineResponse;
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

import java.util.List;

/**
 * Controlador REST que expone las operaciones HTTP sobre máquinas industriales.
 *
 * <p>Delega los casos de uso en {@link MachineService} y devuelve sus resultados mediante el
 * contrato estándar {@link ApiSuccessResponse}.</p>
 */
@Tag(
        name = "Máquinas",
        description = "Consulta y gestión de los activos industriales de la aplicación."
)
@RestController
@RequestMapping("/api/machines")
@RequiredArgsConstructor
public class MachineController {

    private final MachineService machineService;

    /**
     * Obtiene los estados operativos disponibles para su selección en la API.
     *
     * @return respuesta HTTP 200 con las opciones de catálogo de estados y su marca temporal
     */
    @Operation(
            summary = "Obtiene los estados de máquinas",
            description = "Devuelve el catálogo de estados operativos disponibles para las máquinas."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Estados de máquinas obtenidos correctamente."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            )
    })
    @GetMapping("/statuses")
    public ResponseEntity<ApiSuccessResponse<List<CatalogOptionResponse>>> listAllStatuses() {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        machineService.getAllStatuses(),
                        "Estados de máquinas obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de máquinas registradas.
     *
     * @param page índice de página basado en cero
     * @param size número de máquinas por página
     * @return respuesta HTTP 200 con la página de máquinas y su marca temporal
     */
    @Operation(
            summary = "Obtiene máquinas paginadas",
            description = "Devuelve una página de máquinas registradas ordenada por identificador."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Máquinas obtenidas correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Los parámetros de paginación no son válidos."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            )
    })
    @GetMapping
    public ResponseEntity<ApiSuccessResponse<PageResponse<MachineResponse>>> findAllMachines(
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
                    description = "Número de máquinas por página.",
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
                        machineService.getAllMachines(page, size),
                        "Máquinas obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una máquina por su identificador.
     *
     * @param id identificador positivo de la máquina solicitada
     * @return respuesta HTTP 200 con la máquina y su marca temporal
     */
    @Operation(
            summary = "Obtiene una máquina por identificador",
            description = "Devuelve los datos de la máquina solicitada."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Máquina obtenida correctamente."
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
                    responseCode = "404",
                    description = "No existe una máquina con el identificador indicado."
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<MachineResponse>> findMachineById(
            @Parameter(
                    description = "Identificador técnico de la máquina.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        machineService.getMachineById(id),
                        "Máquina obtenida correctamente."
                )
        );
    }

    /**
     * Obtiene una página de máquinas cuyo código patrimonial contiene el texto indicado.
     *
     * <p>El término se elimina de espacios exteriores antes de delegar la búsqueda, que no
     * distingue entre mayúsculas y minúsculas.</p>
     *
     * @param assetCode texto parcial obligatorio con el que filtrar el código patrimonial
     * @param page índice de página basado en cero
     * @param size número de máquinas por página
     * @return respuesta HTTP 200 con la página de máquinas coincidentes y su marca temporal
     */
    @Operation(
            summary = "Busca máquinas por código patrimonial",
            description = """
                Devuelve máquinas cuyo código patrimonial contiene el texto indicado.
                La búsqueda no distingue entre mayúsculas y minúsculas.
                """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Máquinas obtenidas correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El código patrimonial o la paginación no son válidos."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            )
    })
    @GetMapping("/by-asset-code")
    public ResponseEntity<ApiSuccessResponse<PageResponse<MachineResponse>>> findMachinesByAssetCode(
            @Parameter(
                    description = "Texto parcial del código patrimonial.",
                    example = "MAQ-0001"
            )
            @RequestParam("assetCode")
            @NotBlank(message = "El código patrimonial es obligatorio.")
            @Size(
                    min = MachineValidationConstraints.MIN_ASSET_CODE_LENGTH,
                    max = MachineValidationConstraints.MAX_ASSET_CODE_LENGTH,
                    message = "El código patrimonial debe tener entre {min} y {max} caracteres."
            )
            String assetCode,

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
                    description = "Número de máquinas por página.",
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
                        machineService.getMachinesByAssetCode(page, size, assetCode.strip()),
                        "Máquinas obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de máquinas cuyo número de serie contiene el texto indicado.
     *
     * <p>El término se elimina de espacios exteriores antes de delegar la búsqueda, que no
     * distingue entre mayúsculas y minúsculas.</p>
     *
     * @param serialNumber texto parcial obligatorio con el que filtrar el número de serie
     * @param page índice de página basado en cero
     * @param size número de máquinas por página
     * @return respuesta HTTP 200 con la página de máquinas coincidentes y su marca temporal
     */
    @Operation(
            summary = "Busca máquinas por número de serie",
            description = """
                Devuelve máquinas cuyo número de serie contiene el texto indicado.
                La búsqueda no distingue entre mayúsculas y minúsculas.
                """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Máquinas obtenidas correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El número de serie o la paginación no son válidos."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            )
    })
    @GetMapping("/by-serial-number")
    public ResponseEntity<ApiSuccessResponse<PageResponse<MachineResponse>>> findMachinesBySerialNumber(
            @Parameter(
                    description = "Texto parcial del número de serie.",
                    example = "SN-MAQ-0001"
            )
            @RequestParam("serialNumber")
            @NotBlank(message = "El número de serie es obligatorio.")
            @Size(
                    min = MachineValidationConstraints.MIN_SERIAL_NUMBER_LENGTH,
                    max = MachineValidationConstraints.MAX_SERIAL_NUMBER_LENGTH,
                    message = "El número de serie debe tener entre {min} y {max} caracteres."
            )
            String serialNumber,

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
                    description = "Número de máquinas por página.",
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
                        machineService.getMachinesBySerialNumber(page, size, serialNumber.strip()),
                        "Máquinas obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de máquinas según su estado operativo.
     *
     * @param status estado obligatorio con el que filtrar las máquinas
     * @param page índice de página basado en cero
     * @param size número de máquinas por página
     * @return respuesta HTTP 200 con la página de máquinas y su marca temporal
     */
    @Operation(
            summary = "Filtra máquinas por estado operativo",
            description = "Devuelve una página de máquinas con el estado operativo indicado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Máquinas obtenidas correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El estado o los parámetros de paginación no son válidos."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            )
    })
    @GetMapping("/by-status")
    public ResponseEntity<ApiSuccessResponse<PageResponse<MachineResponse>>> findMachinesByStatus(
            @Parameter(
                    description = "Estado operativo por el que se filtran las máquinas.",
                    example = "ACTIVE"
            )
            @RequestParam("status")
            MachineStatus status,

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
                    description = "Número de máquinas por página.",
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
                        machineService.getMachinesByStatus(page, size, status),
                        "Máquinas obtenidas correctamente."
                )
        );
    }

    /**
     * Registra una máquina a partir de una solicitud administrativa validada.
     *
     * @param request datos de la máquina que se desea registrar
     * @return respuesta HTTP 201 con la máquina creada y la cabecera {@code Location} del recurso
     */
    @Operation(
            summary = "Registra una máquina",
            description = """
                Crea una máquina industrial con un código patrimonial único.
                El código se normaliza a mayúsculas antes de persistirse.
                """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Máquina creada correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El cuerpo de la solicitud contiene datos inválidos."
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
                    description = "El código patrimonial o el número de serie ya están en uso."
            )
    })
    @PostMapping
    public ResponseEntity<ApiSuccessResponse<MachineResponse>> createMachine(
            @Valid
            @RequestBody CreateMachineRequest request
    ) {
        MachineResponse machine = machineService.createMachine(request);

        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(machine.id())
                        .toUri()
        ).body(
                ApiSuccessResponse.success(
                        machine,
                        "Máquina creada correctamente."
                )

        );
    }

    /**
     * Actualiza los datos administrativos ordinarios de una máquina.
     *
     * <p>El código patrimonial se corrige mediante un caso de uso independiente y la fecha de
     * puesta en servicio permanece inmutable.</p>
     *
     * @param id identificador positivo de la máquina que se desea actualizar
     * @param request datos actualizables que sustituyen los datos actuales de la máquina
     * @return respuesta HTTP 200 con la máquina actualizada y su marca temporal
     */
    @Operation(
            summary = "Actualiza una máquina",
            description = """
                Sustituye los datos administrativos ordinarios de una máquina.
                No modifica el código patrimonial ni la fecha de puesta en servicio.
                """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Máquina actualizada correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador o el cuerpo de la solicitud no son válidos."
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
                    description = "No existe una máquina con el identificador indicado."
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El número de serie ya pertenece a otra máquina."
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<MachineResponse>> updateMachine(
            @Parameter(
                    description = "Identificador técnico de la máquina que se actualiza.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody UpdateMachineRequest request
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        machineService.updateMachine(id, request),
                        "Máquina actualizada correctamente."
                )
        );
    }

    /**
     * Corrige el código patrimonial de una máquina mediante un caso de uso específico.
     *
     * @param id identificador positivo de la máquina cuyo código se desea corregir
     * @param request solicitud con el nuevo código patrimonial normalizado y validado
     * @return respuesta HTTP 200 con la máquina actualizada y su marca temporal
     */
    @Operation(
            summary = "Corrige el código patrimonial de una máquina",
            description = """
                Sustituye exclusivamente el código patrimonial de la máquina.
                El nuevo código se normaliza a mayúsculas.
                """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Código patrimonial actualizado correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador o el nuevo código patrimonial no son válidos."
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
                    description = "No existe una máquina con el identificador indicado."
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El código patrimonial ya pertenece a otra máquina."
            )
    })
    @PutMapping("/{id}/asset-code")
    public ResponseEntity<ApiSuccessResponse<MachineResponse>> updateMachineAssetCode(
            @Parameter(
                    description = "Identificador técnico de la máquina cuyo código se corrige.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody UpdateAssetCodeRequest request
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        machineService.updateMachineAssetCode(id, request),
                        "Código patrimonial de la máquina actualizado correctamente."
                )
        );
    }
}
