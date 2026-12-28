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
import eus.birtlh.g3.machine.exception.AssetCodeAlreadyInUseException;
import eus.birtlh.g3.machine.exception.MachineNotFoundException;
import eus.birtlh.g3.machine.exception.SerialNumberAlreadyInUseException;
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
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

/**
 * Controlador REST para la consulta y gestión de máquinas industriales.
 */
@Tag(
        name = "Máquinas",
        description = "Consulta, registro y actualización de máquinas industriales."
)
@RestController
@RequestMapping("/api/machines")
@RequiredArgsConstructor
public class MachineController {

    private final MachineService machineService;

    /**
     * Obtiene el catálogo de estados operativos de las máquinas.
     *
     * @return respuesta HTTP 200 con la lista de estados operativos, cada uno con su código y descripción
     */
    @Operation(
            summary = "Obtiene los estados operativos disponibles",
            description = "Permite consultar los estados operativos admitidos por la API."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la lista de estados operativos con su código y descripción."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    )
            }
    )
    @GetMapping("/statuses")
    public ResponseEntity<ApiSuccessResponse<List<CatalogOptionResponse>>> listAllStatuses() {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        machineService.getAllStatuses(),
                        "Estados operativos obtenidos correctamente."
                )
        );
    }

    // TODO: Validar el desplazamiento (long) page * size en todos los listados paginados
    //  y devolver HTTP 400 si supera Integer.MAX_VALUE.

    /**
     * Obtiene una página de máquinas registradas.
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de máquinas por página
     * @return respuesta HTTP 200 con una página de máquinas registradas
     */
    @Operation(
            summary = "Lista máquinas",
            description = "Permite consultar las máquinas registradas por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de máquinas, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    )
            }
    )
    @GetMapping
    public ResponseEntity<ApiSuccessResponse<PageResponse<MachineResponse>>> findAllMachines(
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
                        machineService.getAllMachines(page, size),
                        "Máquinas obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una máquina por su ID.
     *
     * @param id ID positivo de la máquina solicitada
     * @return respuesta HTTP 200 con los datos de la máquina encontrada
     * @throws MachineNotFoundException si no existe una máquina con el ID indicado
     */
    @Operation(
            summary = "Obtiene una máquina por ID",
            description = "Permite consultar los datos de una máquina registrada."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve los datos de la máquina encontrada."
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
                            responseCode = "404",
                            description = "No existe una máquina con el ID indicado."
                    )
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<MachineResponse>> findMachineById(
            @Parameter(
                    description = "ID de la máquina que se consulta.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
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
     * <p>Se eliminan los espacios al principio y al final del texto antes de buscar.
     * La búsqueda no distingue entre mayúsculas y minúsculas.</p>
     *
     * @param assetCode texto de búsqueda del código patrimonial
     * @param page      número de página. La primera página es la 0.
     * @param size      número de máquinas por página
     * @return respuesta HTTP 200 con una página de máquinas coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Busca máquinas por código patrimonial",
            description = "Devuelve una página de máquinas cuyo código patrimonial contiene el texto indicado, sin distinguir entre mayúsculas y minúsculas. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de máquinas, que puede estar vacía."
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
    @GetMapping("/by-asset-code")
    public ResponseEntity<ApiSuccessResponse<PageResponse<MachineResponse>>> findMachinesByAssetCode(
            @Parameter(
                    description = "Texto de búsqueda del código patrimonial.",
                    example = "MAQ-43"
            )
            @RequestParam("assetCode")
            @NotBlank(message = "El texto de búsqueda del código patrimonial es obligatorio.")
            @Size(
                    min = MachineValidationConstraints.MIN_ASSET_CODE_LENGTH,
                    max = MachineValidationConstraints.MAX_ASSET_CODE_LENGTH,
                    message = "El texto de búsqueda del código patrimonial debe tener entre {min} y {max} caracteres."
            )
            @NonNull
            String assetCode,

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
                        machineService.getMachinesByAssetCode(
                                page,
                                size,
                                assetCode.strip()
                        ),
                        "Máquinas obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de máquinas cuyo número de serie contiene el texto indicado.
     *
     * <p>Se eliminan los espacios al principio y al final del texto antes de buscar.
     * La búsqueda no distingue entre mayúsculas y minúsculas.</p>
     *
     * @param serialNumber texto de búsqueda del número de serie
     * @param page         número de página. La primera página es la 0.
     * @param size         número de máquinas por página
     * @return respuesta HTTP 200 con una página de máquinas coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Busca máquinas por número de serie",
            description = "Devuelve una página de máquinas cuyo número de serie contiene el texto indicado, sin distinguir entre mayúsculas y minúsculas. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de máquinas, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Los parámetros de búsqueda o paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    )
            }
    )
    @GetMapping("/by-serial-number")
    public ResponseEntity<ApiSuccessResponse<PageResponse<MachineResponse>>> findMachinesBySerialNumber(
            @Parameter(
                    description = "Texto de búsqueda del número de serie.",
                    example = "SN-MAQ-00"
            )
            @RequestParam("serialNumber")
            @NotBlank(message = "El texto de búsqueda del número de serie es obligatorio.")
            @Size(
                    min = MachineValidationConstraints.MIN_SERIAL_NUMBER_LENGTH,
                    max = MachineValidationConstraints.MAX_SERIAL_NUMBER_LENGTH,
                    message = "El texto de búsqueda del número de serie debe tener entre {min} y {max} caracteres."
            )
            @NonNull
            String serialNumber,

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
                        machineService.getMachinesBySerialNumber(
                                page,
                                size,
                                serialNumber.strip()
                        ),
                        "Máquinas obtenidas correctamente."
                )
        );
    }

    /**
     * Obtiene una página de máquinas según su estado operativo.
     *
     * @param status estado obligatorio con el que filtrar las máquinas
     * @param page   número de página. La primera página es la 0.
     * @param size   número de máquinas por página
     * @return respuesta HTTP 200 con una página de máquinas con el estado indicado, que puede estar vacía
     */
    @Operation(
            summary = "Filtra máquinas por estado operativo",
            description = "Devuelve una página de máquinas con el estado operativo indicado. "
                    + "Los resultados se ordenan por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de máquinas, que puede estar vacía."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El código del estado operativo o los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    )
            }
    )
    @GetMapping("/by-status")
    public ResponseEntity<ApiSuccessResponse<PageResponse<MachineResponse>>> findMachinesByStatus(
            @Parameter(
                    description = "Código del estado operativo. Los códigos disponibles se pueden consultar en `/api/machines/statuses`.",
                    example = "ACTIVE"
            )
            @RequestParam("status")
            MachineStatus status,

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
                        machineService.getMachinesByStatus(
                                page,
                                size,
                                status
                        ),
                        "Máquinas obtenidas correctamente."
                )
        );
    }

    /**
     * Registra una máquina industrial en estado inicial {@link MachineStatus#ACTIVE}.
     *
     * @param createMachineRequest código patrimonial, nombre, fecha de puesta en servicio y datos opcionales de la máquina
     * @return respuesta HTTP 201 con la máquina creada y la cabecera {@code Location} del recurso
     * @throws AssetCodeAlreadyInUseException    si el código patrimonial ya está en uso
     * @throws SerialNumberAlreadyInUseException si el número de serie ya está en uso
     */
    @Operation(
            summary = "Registra una máquina",
            description = "Un administrador registra una máquina con un código patrimonial único. "
                    + "La máquina se crea en estado `ACTIVE`. "
                    + "El código patrimonial se normaliza a mayúsculas."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Devuelve los datos de la máquina creada.",
                            headers = @Header(
                                    name = "Location",
                                    description = "URL de la máquina creada.",
                                    schema = @Schema(type = "string", format = "uri")
                            )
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
            }
    )
    @PostMapping
    public ResponseEntity<ApiSuccessResponse<MachineResponse>> createMachine(
            @Valid
            @RequestBody
            CreateMachineRequest createMachineRequest
    ) {
        MachineResponse machine = machineService.createMachine(createMachineRequest);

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
     * Actualiza los datos y el estado operativo de una máquina.
     *
     * <p>Se conservan el código patrimonial y la fecha de puesta en servicio.</p>
     *
     * @param id                   ID positivo de la máquina que se actualiza
     * @param updateMachineRequest nombre, fabricante, modelo, número de serie, ubicación y estado operativo
     * @return respuesta HTTP 200 con los datos de la máquina actualizada
     * @throws MachineNotFoundException          si no existe una máquina con el ID indicado
     * @throws SerialNumberAlreadyInUseException si el número de serie ya está en uso
     */
    @Operation(
            summary = "Actualiza una máquina",
            description = "Actualiza el nombre, el fabricante, el modelo, el número de serie, la ubicación y el estado operativo de la máquina. "
                    + "Los campos opcionales omitidos quedan sin valor. "
                    + "Se conservan el código patrimonial y la fecha de puesta en servicio."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve los datos de la máquina actualizada."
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
                            description = "No existe una máquina con el ID indicado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "El número de serie ya pertenece a otra máquina."
                    )
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<MachineResponse>> updateMachine(
            @Parameter(
                    description = "ID de la máquina que se actualiza.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody
            UpdateMachineRequest updateMachineRequest
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        machineService.updateMachine(id, updateMachineRequest),
                        "Máquina actualizada correctamente."
                )
        );
    }

    /**
     * Corrige el código patrimonial de una máquina.
     *
     * @param id                     ID positivo de la máquina cuyo código patrimonial se corrige
     * @param updateAssetCodeRequest nuevo código patrimonial de la máquina
     * @return respuesta HTTP 200 con los datos de la máquina y su código patrimonial actualizado
     * @throws MachineNotFoundException       si no existe una máquina con el ID indicado
     * @throws AssetCodeAlreadyInUseException si el código patrimonial ya está en uso
     */
    @Operation(
            summary = "Corrige el código patrimonial de una máquina",
            description = "Actualiza únicamente el código patrimonial de la máquina. "
                    + "El código recibido se normaliza a mayúsculas."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve los datos de la máquina con el código patrimonial actualizado."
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
                            description = "No existe una máquina con el ID indicado."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "El código patrimonial ya pertenece a otra máquina."
                    )
            }
    )
    @PutMapping("/{id}/asset-code")
    public ResponseEntity<ApiSuccessResponse<MachineResponse>> updateMachineAssetCode(
            @Parameter(
                    description = "ID de la máquina cuyo código patrimonial se corrige.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody
            UpdateAssetCodeRequest updateAssetCodeRequest
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        machineService.updateMachineAssetCode(id, updateAssetCodeRequest),
                        "Código patrimonial de la máquina actualizado correctamente."
                )
        );
    }
}
