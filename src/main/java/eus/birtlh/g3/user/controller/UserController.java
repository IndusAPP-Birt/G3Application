package eus.birtlh.g3.user.controller;

import eus.birtlh.g3.common.PaginationConstants;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserValidationConstraints;
import eus.birtlh.g3.user.dto.CreateUserRequest;
import eus.birtlh.g3.user.dto.ResetUserPasswordRequest;
import eus.birtlh.g3.user.dto.UpdateUserRequest;
import eus.birtlh.g3.user.dto.UserResponse;
import eus.birtlh.g3.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

/**
 * Controlador REST que expone las operaciones HTTP sobre usuarios.
 *
 * <p>Delega los casos de uso en {@link UserService} y devuelve sus resultados mediante el
 * contrato estándar {@link ApiSuccessResponse}.</p>
 */
@Tag(
        name = "Usuarios",
        description = "Gestión de usuarios, perfiles, credenciales y roles de la aplicación."
)
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Obtiene los roles disponibles para su selección en la API.
     *
     * @return respuesta HTTP 200 con las opciones de catálogo de roles y su marca temporal
     */
    @Operation(
            summary = "Obtiene los roles disponibles",
            description = "Devuelve el catálogo de roles que puede asignarse a un usuario."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Roles obtenidos correctamente."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "La operación requiere el rol de administrador."
            )
    })
    @GetMapping("/roles")
    public ResponseEntity<ApiSuccessResponse<List<CatalogOptionResponse>>> listAllRoles() {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        userService.getAllRoles(),
                        "Roles obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de usuarios registrados.
     *
     * @param page índice de página basado en cero
     * @param size número de usuarios por página
     * @return respuesta HTTP 200 con la página de usuarios y su marca temporal
     */
    @Operation(
            summary = "Obtiene usuarios paginados",
            description = "Devuelve una página de usuarios registrados ordenada por identificador."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuarios obtenidos correctamente."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<UserResponse>>> findAllUsers(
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
                    description = "Número de usuarios por página.",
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
                        userService.getAllUsers(page, size),
                        "Usuarios obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene un usuario por su identificador.
     *
     * @param id identificador positivo del usuario solicitado
     * @return respuesta HTTP 200 con el usuario y su marca temporal
     */
    @Operation(
            summary = "Obtiene un usuario por identificador",
            description = "Devuelve los datos del usuario solicitado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario obtenido correctamente."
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
                    description = "No existe un usuario con el identificador indicado."
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<UserResponse>> findUserById(
            @Parameter(
                    description = "Identificador técnico del usuario.",
                    example = "1"
            )
            @PathVariable
            @Positive (message = "El identificador debe ser mayor que cero.")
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
     * Obtiene un usuario por su código funcional único.
     *
     * @param userCode código funcional con el formato {@code USR} seguido de siete dígitos
     * @return respuesta HTTP 200 con el usuario y su marca temporal
     */
    @Operation(
            summary = "Obtiene un usuario por código funcional",
            description = "Devuelve los datos del usuario identificado por su código funcional único e inmutable."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario obtenido correctamente."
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
                    description = "No existe un usuario con el código funcional indicado."
            )
    })
    @GetMapping("/by-code/{userCode}")
    public ResponseEntity<ApiSuccessResponse<UserResponse>> findByUserCode(
            @Parameter(
                    description = "Código funcional único del usuario.",
                    example = "USR0000001"
            )
            @PathVariable
            @Pattern(
                    regexp = "(?i)USR\\d{7}",
                    message = "El código debe tener el formato USR seguido de siete dígitos."
            )
            String userCode
    ) {
        return  ResponseEntity.ok(
                ApiSuccessResponse.success(
                        userService.getUserByCode(userCode),
                        "Usuario obtenido correctamente."
                )
        );
    }

    /**
     * Obtiene el perfil público del usuario identificado por el JWT de la petición.
     *
     * @param jwt token JWT validado del que se obtiene el email del usuario autenticado
     * @return respuesta HTTP 200 con el usuario autenticado y su marca temporal
     */
    @Operation(
            summary = "Obtiene el perfil del usuario autenticado",
            description = "Devuelve los datos públicos del usuario identificado por el JWT de la petición."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario obtenido correctamente."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No se ha proporcionado un JWT válido."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe el usuario identificado por el JWT."
            )
    })
    @GetMapping("/me")
    public ResponseEntity<ApiSuccessResponse<UserResponse>> getAuthenticatedUser(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        userService.getAuthenticatedUser(jwt.getSubject()),
                        "Usuario obtenido correctamente."
                )
        );
    }

    /**
     * Obtiene una página de usuarios cuyo correo electrónico contiene el texto indicado.
     *
     * <p>El término no necesita ser una dirección de correo completa; permite buscar fragmentos
     * del nombre local, del dominio o de ambos.</p>
     *
     * @param email término parcial obligatorio con el que filtrar el correo electrónico
     * @param page índice de página basado en cero
     * @param size número de usuarios por página
     * @return respuesta HTTP 200 con la página de usuarios coincidentes y su marca temporal
     */
    @Operation(
            summary = "Busca usuarios por correo electrónico",
            description = """
                Devuelve usuarios cuyo correo contiene el texto indicado.
                La búsqueda no exige una dirección de correo completa.
                """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuarios obtenidos correctamente."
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
    @GetMapping("/by-email")
    public ResponseEntity<ApiSuccessResponse<PageResponse<UserResponse>>> findUsersByEmail(
            @Parameter(
                    description = "Texto parcial que debe contener el correo electrónico.",
                    example = "birtlh"
            )
            @RequestParam("email")
            @NotBlank(message = "La dirección de correo electrónico es obligatoria.")
            @Size(
                    max = UserValidationConstraints.MAX_EMAIL_LENGTH,
                    message = "La dirección de correo electrónico no puede superar los {max} caracteres."
            )
            String email,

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
                        userService.getUsersByEmail(page, size, email),
                        "Usuarios obtenidos correctamente."
                )
        );
    }

    /**
     * Obtiene una página de usuarios según su estado de acceso.
     *
     * @param enabled {@code true} para usuarios habilitados; {@code false} para deshabilitados
     * @param page índice de página basado en cero
     * @param size número de usuarios por página
     * @return respuesta HTTP 200 con la página de usuarios y su marca temporal
     */
    @Operation(
            summary = "Filtra usuarios por estado de acceso",
            description = "Devuelve una página de usuarios habilitados o deshabilitados."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuarios obtenidos correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Los parámetros de filtrado o paginación no son válidos."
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
    public ResponseEntity<ApiSuccessResponse<PageResponse<UserResponse>>> findUsersByEnabled(
            @Parameter(
                    description = "Indica si se buscan usuarios habilitados.",
                    example = "true"
            )
            @RequestParam("enabled")
            boolean enabled,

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
     * @param page índice de página basado en cero
     * @param size número de usuarios por página
     * @return respuesta HTTP 200 con la página de usuarios coincidentes y su marca temporal
     */
    @Operation(
            summary = "Filtra usuarios por rol",
            description = "Devuelve una página de usuarios con el rol indicado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuarios obtenidos correctamente."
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
    })
    @GetMapping("/by-role")
    public ResponseEntity<ApiSuccessResponse<PageResponse<UserResponse>>> findUsersByRole(
            @Parameter(
                    description = "Rol por el que se filtran los usuarios.",
                    example = "ROLE_INSPECTOR"
            )
            @RequestParam("role")
            Role role,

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
     * Obtiene usuarios habilitados con el rol solicitado.
     *
     * <p>La administración puede consultar cualquier rol. Un inspector solo puede consultar
     * técnicos de mantenimiento habilitados para asignarlos a incidencias.</p>
     *
     * @param role rol de los usuarios habilitados que se desea consultar
     * @param page índice de página basado en cero
     * @param size número de usuarios por página
     * @param jwt token JWT validado del que se obtiene el usuario autenticado
     * @return respuesta HTTP 200 con la página de usuarios habilitados y su marca temporal
     */
    @Operation(
            summary = "Obtiene usuarios habilitados por rol",
            description = """
                Devuelve usuarios habilitados con el rol solicitado.
                La administración puede consultar cualquier rol y un inspector solo técnicos de
                mantenimiento habilitados.
                """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuarios habilitados obtenidos correctamente."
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
                    description = "El usuario autenticado no puede consultar usuarios habilitados con el rol solicitado."
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe el usuario identificado por el JWT."
            )
    })
    @GetMapping("/active-by-role")
    public ResponseEntity<ApiSuccessResponse<PageResponse<UserResponse>>> findActiveUsersByRole(
            @Parameter(
                    description = "Rol por el que se filtran los usuarios.",
                    example = "ROLE_INSPECTOR"
            )
            @RequestParam("role")
            Role role,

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

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        userService.getActiveUsersByRole(page, size, role, jwt.getSubject()),
                        "Usuarios obtenidos correctamente."
                )
        );
    }

    /**
     * Crea un usuario a partir de una solicitud administrativa validada.
     *
     * @param request datos del usuario que se desea crear
     * @return respuesta HTTP 201 con el usuario creado y la cabecera {@code Location} del recurso
     */
    @PostMapping
    @Operation(
            summary = "Crea un usuario",
            description = """
                Registra un usuario con el rol indicado.
                La contraseña se almacena como hash y el correo se normaliza a minúsculas.
                """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuario creado correctamente."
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
                    description = "Ya existe un usuario con el correo electrónico indicado."
            )
    })
    public ResponseEntity<ApiSuccessResponse<UserResponse>> createUser(
            @Valid
            @RequestBody CreateUserRequest request
    ) {
        UserResponse user = userService.createUser(request);

        return ResponseEntity.created(
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(user.id())
                        .toUri()
        ).body(
                ApiSuccessResponse.success(
                        user,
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
     * @param id identificador positivo del usuario que se desea actualizar
     * @param request datos administrables que sustituyen los datos actuales del usuario
     * @return respuesta HTTP 200 con el usuario actualizado y su marca temporal
     */
    @Operation(
            summary = "Actualiza un usuario",
            description = """
                Sustituye los datos administrativos del usuario, excepto su contraseña.
                El correo se normaliza a minúsculas.
                Un administrador no puede deshabilitarse ni cambiar su propio rol, y debe
                permanecer al menos un administrador habilitado.
                """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario actualizado correctamente."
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
                    description = "No existe un usuario con el identificador indicado."
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El correo electrónico pertenece a otro usuario, el administrador autenticado intenta deshabilitarse o cambiar su rol, o la actualización dejaría el sistema sin administradores habilitados."
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiSuccessResponse<UserResponse>> updateUser(
            @Parameter(
                    description = "Identificador técnico del usuario que se actualiza.",
                    example = "1"
            )
            @PathVariable
            @Positive (message = "El identificador debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody UpdateUserRequest request,

            @AuthenticationPrincipal
            Jwt jwt
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        userService.updateUser(id, request, jwt.getSubject()),
                        "Usuario actualizado correctamente."
                )
        );
    }

    /**
     * Restablece la contraseña de un usuario a partir de una solicitud administrativa validada.
     *
     * @param id identificador positivo del usuario cuya contraseña se desea restablecer
     * @param request nueva contraseña validada
     * @return respuesta HTTP 200 con el usuario actualizado y su marca temporal
     */
    @Operation(
            summary = "Restablece la contraseña de un usuario",
            description = """
                Sustituye la contraseña del usuario indicado.
                La contraseña recibida se almacena como hash.
                """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Contraseña restablecida correctamente."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El identificador o la nueva contraseña no son válidos."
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
                    description = "No existe un usuario con el identificador indicado."
            )
    })
    @PutMapping("/{id}/password")
    public ResponseEntity<ApiSuccessResponse<UserResponse>> resetUserPassword(
            @Parameter(
                    description = "Identificador técnico del usuario cuya contraseña se restablece.",
                    example = "1"
            )
            @PathVariable
            @Positive(message = "El identificador debe ser mayor que cero.")
            Long id,

            @Valid
            @RequestBody ResetUserPasswordRequest request
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        userService.resetUserPassword(id, request),
                        "Contraseña restablecida correctamente."
                )
        );
    }
}
