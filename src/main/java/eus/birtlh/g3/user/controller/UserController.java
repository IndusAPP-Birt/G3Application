package eus.birtlh.g3.user.controller;

import eus.birtlh.g3.common.PaginationConstants;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserService;
import eus.birtlh.g3.user.UserValidationConstraints;
import eus.birtlh.g3.user.dto.CreateUserRequest;
import eus.birtlh.g3.user.dto.ResetUserPasswordRequest;
import eus.birtlh.g3.user.dto.UpdateUserRequest;
import eus.birtlh.g3.user.dto.UserResponse;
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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

/**
 * Controlador REST para la consulta y administración de usuarios.
 * Incluye la consulta del perfil propio y la búsqueda de usuarios habilitados por rol
 * según los permisos del solicitante.
 */
@Tag(
        name = "Usuarios",
        description = "Consulta de usuarios, perfiles y roles. Alta, actualización y restablecimiento de contraseñas."
)
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Obtiene el catálogo de roles de usuario.
     *
     * @return respuesta HTTP 200 con la lista de roles, cada uno con su código y descripción
     */
    @Operation(
            summary = "Obtiene los roles disponibles",
            description = """
                    Permite a un administrador consultar los roles que puede asignar al crear o editar un usuario.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve la lista de roles con su código y descripción."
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
    @GetMapping("/roles")
    public ResponseEntity<ApiSuccessResponse<List<CatalogOptionResponse>>> listAllRoles() {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        userService.getAllRoles(),
                        "Roles obtenidos correctamente."
                )
        );
    }

    // Consultas administrativas.
    // TODO: Validar el desplazamiento (long) page * size en todos los listados paginados
    //  y devolver HTTP 400 si supera Integer.MAX_VALUE.

    /**
     * Obtiene una página de usuarios registrados.
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de usuarios por página
     * @return respuesta HTTP 200 con una página de usuarios registrados
     */
    @Operation(
            summary = "Lista usuarios",
            description = "Permite a un administrador consultar los usuarios registrados por ID descendente."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de usuarios registrados."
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
            }
    )
    @GetMapping
    public ResponseEntity<ApiSuccessResponse<PageResponse<UserResponse>>> findAllUsers(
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
                    description = "Número de usuarios por página.",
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
                        userService.getAllUsers(page, size),
                        "Usuarios obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de usuarios cuyo código funcional contiene el texto indicado.
     *
     * @param codeFragment texto de búsqueda del código funcional
     * @param page         número de página. La primera página es la 0.
     * @param size         número de usuarios por página
     * @return respuesta HTTP 200 con una página de usuarios coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Busca usuarios por código funcional",
            description = """
                    Devuelve una página de usuarios cuyo código funcional contiene el texto indicado,
                    sin distinguir entre mayúsculas y minúsculas.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve la página de resultados. Si no hay coincidencias, la página está vacía.
                                    """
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
    @GetMapping("/by-code")
    public ResponseEntity<ApiSuccessResponse<PageResponse<UserResponse>>> findUsersByCode(
            @Parameter(
                    description = "Texto de búsqueda del código funcional.",
                    example = "7040"
            )
            @RequestParam("code")
            @NotBlank(
                    message = "El texto de búsqueda del código funcional es obligatorio."
            )
            @Size(
                    max = 10,
                    message = "El texto de búsqueda del código funcional no puede superar los {max} caracteres."
            )
            String codeFragment,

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
                    description = "Número de usuarios por página.",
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
                        userService.getUsersByCode(page, size, codeFragment),
                        "Usuarios obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de usuarios cuyo correo electrónico contiene el texto indicado.
     *
     * <p>La búsqueda admite fragmentos del correo electrónico e ignora las diferencias entre
     * mayúsculas y minúsculas.</p>
     *
     * @param emailFragment texto de búsqueda del correo electrónico
     * @param page          número de página. La primera página es la 0.
     * @param size          número de usuarios por página
     * @return respuesta HTTP 200 con una página de usuarios coincidentes, que puede estar vacía
     */
    @Operation(
            summary = "Busca usuarios por correo electrónico",
            description = """
                    Devuelve una página de usuarios cuyo correo electrónico contiene el texto indicado,
                    sin distinguir entre mayúsculas y minúsculas.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = """
                                    Devuelve la página de resultados. Si no hay coincidencias, la página está vacía.
                                    """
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
    @GetMapping("/by-email")
    public ResponseEntity<ApiSuccessResponse<PageResponse<UserResponse>>> findUsersByEmail(
            @Parameter(
                    description = "Texto de búsqueda del correo electrónico.",
                    example = "birt.eus"
            )
            @RequestParam("email")
            @NotBlank(
                    message = "El texto de búsqueda del correo electrónico es obligatorio."
            )
            @Size(
                    max = UserValidationConstraints.MAX_EMAIL_LENGTH,
                    message = "El texto de búsqueda del correo electrónico no puede superar los {max} caracteres."
            )
            String emailFragment,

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
                    description = "Número de usuarios por página.",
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
                        userService.getUsersByEmail(page, size, emailFragment),
                        "Usuarios obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de usuarios según el estado de habilitación de su cuenta.
     *
     * @param enabled {@code true} para cuentas habilitadas y {@code false} para cuentas deshabilitadas
     * @param page    número de página. La primera página es la 0.
     * @param size    número de usuarios por página
     * @return respuesta HTTP 200 con una página de usuarios con el estado de habilitación solicitado
     */
    @Operation(
            summary = "Filtra usuarios por estado de habilitación",
            description = """
                    Devuelve una página de usuarios habilitados o deshabilitados.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de usuarios con el estado de habilitación solicitado."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El estado de habilitación o los parámetros de paginación no son válidos."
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
    @GetMapping("/by-status")
    public ResponseEntity<ApiSuccessResponse<PageResponse<UserResponse>>> findUsersByEnabled(
            @Parameter(
                    description = "true para cuentas habilitadas y false para cuentas deshabilitadas.",
                    example = "true"
            )
            @RequestParam("enabled")
            boolean enabled,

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
                    description = "Número de usuarios por página.",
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
                        userService.getUsersByEnabled(page, size, enabled),
                        "Usuarios obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de usuarios según el rol que tienen asignado.
     *
     * @param role rol obligatorio con el que filtrar los usuarios
     * @param page número de página. La primera página es la 0.
     * @param size número de usuarios por página
     * @return respuesta HTTP 200 con una página de usuarios con el rol solicitado
     */
    @Operation(
            summary = "Filtra usuarios por rol",
            description = """
                    La consulta incluye usuarios habilitados y deshabilitados con el rol indicado.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de usuarios con el rol solicitado."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El rol o los parámetros de paginación no son válidos."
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
    @GetMapping("/by-role")
    public ResponseEntity<ApiSuccessResponse<PageResponse<UserResponse>>> findUsersByRole(
            @Parameter(
                    description = "Rol por el que se filtran los usuarios.",
                    example = "ROLE_INSPECTOR"
            )
            @RequestParam("role")
            Role role,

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
                    description = "Número de usuarios por página.",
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
                        userService.getUsersByRole(page, size, role),
                        "Usuarios obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene un usuario por su ID.
     *
     * @param id ID positivo del usuario solicitado
     * @return respuesta HTTP 200 con el perfil del usuario encontrado
     */
    @Operation(
            summary = "Obtiene un usuario por ID",
            description = "Un administrador puede consultar el perfil de un usuario por su ID numérico."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve el perfil del usuario encontrado."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID debe ser mayor que cero y tener formato de número entero."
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
                            description = "No existe un usuario con el ID indicado."
                    )
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<UserResponse>> findUserById(
            @Parameter(
                    description = "ID del usuario que se consulta.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        userService.getUserById(id),
                        "Usuario obtenido correctamente."
                )
        );
    }

    /**
     * Obtiene el perfil del usuario autenticado.
     *
     * @param jwt JWT validado cuyo sujeto contiene el correo electrónico del usuario autenticado
     * @return respuesta HTTP 200 con el perfil del usuario autenticado
     */
    @Operation(
            summary = "Obtiene el perfil del usuario autenticado",
            description = "Cualquier usuario autenticado puede consultar su propio perfil."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve el perfil del usuario autenticado."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe el usuario identificado por el JWT."
                    )
            }
    )
    @GetMapping("/me")
    public ResponseEntity<ApiSuccessResponse<UserResponse>> getAuthenticatedUser(
            @AuthenticationPrincipal @NonNull Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        userService.getAuthenticatedUser(jwt.getSubject()),
                        "Perfil obtenido correctamente."
                )
        );
    }

    /**
     * Obtiene usuarios habilitados con el rol solicitado.
     *
     * <p>La administración puede consultar cualquier rol. Un inspector solo puede consultar
     * técnicos de mantenimiento habilitados para asignarlos a incidencias.</p>
     *
     * @param role rol de los usuarios habilitados que se desea consultar
     * @param page número de página. La primera página es la 0.
     * @param size número de usuarios por página
     * @param jwt  JWT validado cuyo sujeto contiene el correo electrónico del usuario autenticado
     * @return respuesta HTTP 200 con una página de usuarios habilitados del rol solicitado
     */
    @Operation(
            summary = "Obtiene usuarios habilitados por rol",
            description = """
                    Devuelve una página de usuarios habilitados.
                    Un administrador puede consultar cualquier rol.
                    Un inspector solo puede consultar técnicos de mantenimiento.
                    Los resultados se ordenan por ID descendente.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve una página de usuarios habilitados del rol solicitado."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El rol o los parámetros de paginación no son válidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "No se ha proporcionado un JWT válido."
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = """
                                    La operación requiere el rol de administrador o inspector.
                                    Los inspectores solo pueden consultar técnicos de mantenimiento.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "No existe el usuario identificado por el JWT."
                    )
            }
    )
    @GetMapping("/active-by-role")
    public ResponseEntity<ApiSuccessResponse<PageResponse<UserResponse>>> findActiveUsersByRole(
            @Parameter(
                    description = "Rol por el que se filtran los usuarios.",
                    example = "ROLE_MAINTENANCE_TECHNICIAN"
            )
            @RequestParam("role")
            Role role,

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
                    description = "Número de usuarios por página.",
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

            @AuthenticationPrincipal @NonNull Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        userService.getActiveUsersByRole(
                                page,
                                size,
                                role,
                                jwt.getSubject()
                        ),
                        "Usuarios habilitados obtenidos correctamente."
                )
        );
    }

    /**
     * Crea un usuario con el rol indicado.
     *
     * @param createUserRequest nombre, apellidos opcionales, correo electrónico, contraseña inicial y rol
     * @return respuesta HTTP 201 con el usuario creado y la cabecera {@code Location} del recurso
     */
    @Operation(
            summary = "Crea un usuario",
            description = "Un administrador registra un usuario con el rol indicado. La cuenta se crea habilitada."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Devuelve el perfil del usuario creado.",
                            headers = @Header(
                                    name = "Location",
                                    description = "URL del usuario creado.",
                                    schema = @Schema(
                                            type = "string",
                                            format = "uri"
                                    )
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
                            description = "El correo electrónico indicado ya está en uso."
                    )
            }
    )
    @PostMapping
    public ResponseEntity<ApiSuccessResponse<UserResponse>> createUser(
            @Valid
            @RequestBody
            CreateUserRequest createUserRequest
    ) {
        UserResponse createdUser = userService.createUser(createUserRequest);

        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(createdUser.id())
                        .toUri()
        ).body(
                ApiSuccessResponse.success(
                        createdUser,
                        "Usuario creado correctamente."
                )
        );
    }

    /**
     * Actualiza los datos administrativos de un usuario, excepto su contraseña.
     *
     * <p>Un administrador no puede deshabilitarse ni cambiar su propio rol, y debe
     * permanecer al menos un administrador habilitado tras cualquier actualización.</p>
     *
     * @param id                ID positivo del usuario que se actualiza
     * @param updateUserRequest nombre, apellidos, correo electrónico, rol y estado de habilitación
     * @param jwt               JWT validado cuyo sujeto contiene el correo electrónico del usuario autenticado
     * @return respuesta HTTP 200 con el perfil actualizado del usuario
     */
    @Operation(
            summary = "Actualiza un usuario",
            description = """
                    Actualiza el nombre, los apellidos, el correo electrónico, el rol y el estado
                    de habilitación del usuario. La contraseña se conserva.
                    El administrador autenticado debe conservar su rol y seguir habilitado.
                    Debe permanecer al menos un administrador habilitado.
                    """
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve el perfil actualizado del usuario."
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
                            description = "No existe el usuario indicado o el administrador identificado por el JWT."
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = """
                                    El correo electrónico indicado ya está en uso.
                                    También se devuelve este error si el administrador autenticado intenta deshabilitarse
                                    o cambiar su propio rol, o si la actualización dejaría al sistema sin administradores habilitados.
                                    """
                    )
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<UserResponse>> updateUser(
            @Parameter(
                    description = "ID del usuario que se actualiza.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody
            UpdateUserRequest updateUserRequest,

            @AuthenticationPrincipal
            @NonNull
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        userService.updateUser(
                                id,
                                updateUserRequest,
                                jwt.getSubject()
                        ),
                        "Usuario actualizado correctamente."
                )
        );
    }

    /**
     * Restablece la contraseña del usuario indicado.
     *
     * @param id                       ID del usuario cuya contraseña se restablece
     * @param resetUserPasswordRequest solicitud que contiene la nueva contraseña
     * @return respuesta HTTP 200 con el perfil actualizado del usuario
     */
    @Operation(
            summary = "Restablece la contraseña de un usuario",
            description = "Un administrador establece una nueva contraseña para el usuario indicado."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve el perfil actualizado del usuario tras restablecer su contraseña."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El ID o la nueva contraseña no son válidos."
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
                            description = "No existe un usuario con el ID indicado."
                    )
            }
    )
    @PutMapping("/{id}/password")
    public ResponseEntity<ApiSuccessResponse<UserResponse>> resetUserPassword(
            @Parameter(
                    description = "ID del usuario cuya contraseña se restablece.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El ID debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody
            ResetUserPasswordRequest resetUserPasswordRequest
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        userService.resetUserPassword(id, resetUserPasswordRequest),
                        "Contraseña restablecida correctamente."
                )
        );
    }
}
