package eus.birtlh.g3.user;

import eus.birtlh.g3.common.FunctionalCodeGenerator;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.user.dto.CreateUserRequest;
import eus.birtlh.g3.user.dto.ResetUserPasswordRequest;
import eus.birtlh.g3.user.dto.UpdateUserRequest;
import eus.birtlh.g3.user.dto.UserResponse;
import eus.birtlh.g3.user.exception.AdministrativeAccountProtectionException;
import eus.birtlh.g3.user.exception.EmailAlreadyInUseException;
import eus.birtlh.g3.user.exception.UserAccessDeniedException;
import eus.birtlh.g3.user.exception.UserNotFoundException;
import eus.birtlh.g3.user.mapper.RoleMapper;
import eus.birtlh.g3.user.mapper.UserMapper;
import eus.birtlh.g3.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Servicio de aplicación que coordina los casos de uso de usuarios.
 *
 * <p>Obtiene y persiste entidades {@link User}, y las transforma en DTOs públicos antes de
 * devolverlas a la capa HTTP.</p>
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FunctionalCodeGenerator functionalCodeGenerator;

    /**
     * Obtiene todos los roles disponibles como opciones de catálogo públicas.
     *
     * @return lista de roles disponibles con su código y descripción
     */
    public List<CatalogOptionResponse> getAllRoles() {
        return Arrays.stream(Role.values())
                .map(RoleMapper::toResponse)
                .toList();
    }

    /**
     * Obtiene una página de usuarios registrados como DTOs de respuesta.
     *
     * @param page índice de página basado en cero
     * @param size número de usuarios por página
     * @return página de usuarios públicos; su contenido puede estar vacío
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(int page, int size) {
        Page<User> users = userRepository.findAll(
                PageRequest.of(page, size, Sort.by("id").ascending())
        );

        return new PageResponse<>(
                users.getContent()
                        .stream()
                        .map(UserMapper::toResponse)
                        .toList(),
                users.getNumber(),
                users.getSize(),
                users.getTotalElements(),
                users.getTotalPages()
        );
    }

    /**
     * Obtiene un usuario por su identificador como DTO de respuesta.
     *
     * @param id identificador del usuario solicitado
     * @return DTO público del usuario encontrado
     * @throws UserNotFoundException si no existe un usuario con el identificador indicado
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        "Usuario con id " + id + " no encontrado."
                ));

        return UserMapper.toResponse(user);
    }

    /**
     * Obtiene un usuario por su código funcional único.
     *
     * <p>Normaliza el código a mayúsculas antes de consultar el repositorio para admitir el
     * formato recibido sin distinguir mayúsculas de minúsculas.</p>
     *
     * @param userCode código funcional del usuario solicitado
     * @return DTO público del usuario encontrado
     * @throws UserNotFoundException si no existe un usuario con el código indicado
     */
    @Transactional(readOnly = true)
    public UserResponse getUserByCode(
            String userCode
    ) {
        User user = userRepository.findByUserCode(userCode.toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new UserNotFoundException(
                        "Usuario con código de usuario " + userCode + " no encontrado."
                ));

        return UserMapper.toResponse(user);
    }

    /**
     * Obtiene el usuario identificado por el JWT de la petición autenticada.
     *
     * @param email email normalizado incluido como sujeto del token JWT
     * @return DTO público del usuario autenticado
     * @throws UserNotFoundException si no existe un usuario para el sujeto autenticado
     */
    @Transactional(readOnly = true)
    public UserResponse getAuthenticatedUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(
                        "Usuario autenticado no encontrado."
                ));

        return UserMapper.toResponse(user);
    }

    /**
     * Obtiene una página de usuarios cuyo correo electrónico contiene el texto indicado.
     *
     * <p>Normaliza el término de búsqueda antes de consultar el repositorio y conserva el orden
     * ascendente por identificador.</p>
     *
     * @param page índice de página basado en cero
     * @param size número de usuarios por página
     * @param email término parcial con el que filtrar el correo electrónico
     * @return página de usuarios coincidentes; su contenido puede estar vacío
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsersByEmail(
            int page,
            int size,
            String email
    ) {
        Page<User> users = userRepository.findByEmailContainingIgnoreCase(
                email.strip().toLowerCase(Locale.ROOT),
                PageRequest.of(page, size, Sort.by("id").ascending())
        );

        return new PageResponse<>(
                users.getContent()
                        .stream()
                        .map(UserMapper::toResponse)
                        .toList(),
                users.getNumber(),
                users.getSize(),
                users.getTotalElements(),
                users.getTotalPages()
        );
    }

    /**
     * Obtiene una página de usuarios según su estado de acceso.
     *
     * <p>Conserva el orden ascendente por identificador para que los resultados sean estables
     * entre páginas.</p>
     *
     * @param page índice de página basado en cero
     * @param size número de usuarios por página
     * @param enabled {@code true} para usuarios habilitados; {@code false} para deshabilitados
     * @return página de usuarios con el estado indicado; su contenido puede estar vacío
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsersByEnabled(
            int page,
            int size,
            boolean enabled
    ) {
        Page<User> users = userRepository.findByEnabled(
                enabled,
                PageRequest.of(page, size, Sort.by("id").ascending())
        );

        return new PageResponse<>(
                users.getContent()
                        .stream()
                        .map(UserMapper::toResponse)
                        .toList(),
                users.getNumber(),
                users.getSize(),
                users.getTotalElements(),
                users.getTotalPages()
        );
    }

    /**
     * Obtiene una página de usuarios según el rol que tienen asignado.
     *
     * <p>Conserva el orden ascendente por identificador para que los resultados sean estables
     * entre páginas.</p>
     *
     * @param page índice de página basado en cero
     * @param size número de usuarios por página
     * @param role rol con el que filtrar los usuarios
     * @return página de usuarios con el rol indicado; su contenido puede estar vacío
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsersByRole(
            int page,
            int size,
            Role role
    ) {
        Page<User> users = userRepository.findByRole(
                role,
                PageRequest.of(page, size, Sort.by("id").ascending())
        );

        return new PageResponse<>(
                users.getContent()
                        .stream()
                        .map(UserMapper::toResponse)
                        .toList(),
                users.getNumber(),
                users.getSize(),
                users.getTotalElements(),
                users.getTotalPages()
        );
    }

    /**
     * Obtiene una página de usuarios habilitados con el rol solicitado.
     *
     * <p>Los administradores pueden consultar cualquier rol. Los inspectores solo pueden
     * consultar técnicos de mantenimiento habilitados para asignarlos a incidencias.</p>
     *
     * @param page índice de página basado en cero
     * @param size número de usuarios por página
     * @param role rol de los usuarios habilitados que se desea consultar
     * @param authenticatedUserEmail correo electrónico del usuario autenticado
     * @return página de usuarios habilitados con el rol indicado; su contenido puede estar vacío
     * @throws UserNotFoundException si no existe el usuario identificado por el token
     * @throws UserAccessDeniedException si el usuario no puede consultar el rol solicitado
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getActiveUsersByRole(
            int page,
            int size,
            Role role,
            String authenticatedUserEmail
    ) {
        User authenticatedUser = userRepository.findByEmail(authenticatedUserEmail)
                .orElseThrow(() -> new UserNotFoundException(
                        "Usuario autenticado no encontrado."
                ));

        validateActiveUsersByRoleAccess(authenticatedUser, role);

        Page<User> users = userRepository.findByRoleAndEnabledTrue(
                role,
                PageRequest.of(page, size, Sort.by("id").ascending())
        );

        return new PageResponse<>(
                users.getContent()
                        .stream()
                        .map(UserMapper::toResponse)
                        .toList(),
                users.getNumber(),
                users.getSize(),
                users.getTotalElements(),
                users.getTotalPages()
        );
    }

    /**
     * Crea un usuario a partir de los datos validados de una solicitud administrativa.
     *
     * <p>Codifica la contraseña antes de persistirla y devuelve el usuario creado sin exponer su
     * hash.</p>
     *
     * @param request datos normalizados y validados del usuario que se desea crear
     * @return DTO público del usuario creado
     * @throws EmailAlreadyInUseException si ya existe un usuario con el correo electrónico indicado
     */
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyInUseException(
                    "El email " + request.email() + " ya existe."
            );
        }

        String userCode = functionalCodeGenerator.generate(
                "USR",
                userRepository::existsByUserCode
        );

        User user = userRepository.save(
                new User(
                        userCode,
                        request.name(),
                        request.lastName(),
                        request.email(),
                        passwordEncoder.encode(request.password()),
                        request.role()
                )
        );

        return UserMapper.toResponse(user);
    }

    /**
     * Actualiza los datos administrativos de un usuario, excepto su contraseña.
     *
     * <p>Comprueba que el correo electrónico no pertenezca a otro usuario y protege las cuentas
     * administrativas: el administrador autenticado no puede deshabilitarse ni cambiar su propio
     * rol, y debe permanecer al menos un administrador habilitado. La contraseña se actualiza
     * mediante un caso de uso independiente. Fuerza la sincronización con la base de datos antes
     * de construir la respuesta para incluir la fecha {@code updatedAt} actualizada.</p>
     *
     * @param id identificador del usuario que se desea actualizar
     * @param request datos normalizados y validados que sustituyen los datos administrables
     * @param authenticatedUserEmail correo electrónico incluido como sujeto del JWT administrativo
     * @return DTO público del usuario actualizado
     * @throws UserNotFoundException si no existe un usuario con el identificador indicado
     * @throws EmailAlreadyInUseException si el correo electrónico pertenece a otro usuario
     * @throws AdministrativeAccountProtectionException si el cambio vulnera la protección de las
     * cuentas administrativas
     */
    @Transactional
    public UserResponse updateUser(
            Long id,
            UpdateUserRequest request,
            String authenticatedUserEmail
    ) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        "Usuario con " + id + " no encontrado."
                ));

        User authenticatedUser = userRepository.findByEmail(authenticatedUserEmail)
                .orElseThrow(() -> new UserNotFoundException(
                        "Usuario autenticado no encontrado."
                ));

        validateAdministrativeAccountUpdate(authenticatedUser, user, request);

        if (userRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new EmailAlreadyInUseException(
                    "El email " + request.email() + " ya existe."
            );
        }

        user.changeName(request.name());
        user.changeLastName(request.lastName());
        user.changeEmail(request.email());
        user.changeRole(request.role());

        if (request.enabled()) {
            user.enable();
        } else  {
            user.disable();
        }

        userRepository.flush();

        return UserMapper.toResponse(user);
    }

    /**
     * Restablece la contraseña de un usuario con una solicitud administrativa validada.
     *
     * <p>Codifica la nueva contraseña antes de almacenarla y sincroniza la modificación para que
     * la respuesta incluya la fecha {@code updatedAt} actualizada.</p>
     *
     * @param id identificador del usuario cuya contraseña se desea restablecer
     * @param request nueva contraseña validada
     * @return DTO público del usuario con la contraseña actualizada, sin exponer su hash
     * @throws UserNotFoundException si no existe un usuario con el identificador indicado
     */
    @Transactional
    public UserResponse resetUserPassword(
            Long id,
            ResetUserPasswordRequest request
    ) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        "Usuario con " + id + " no encontrado."
                ));

        user.changePasswordHash(passwordEncoder.encode(request.password()));

        userRepository.flush();

        return UserMapper.toResponse(user);
    }

    /**
     * Comprueba que el usuario autenticado pueda consultar usuarios habilitados con el rol
     * solicitado.
     *
     * <p>La administración puede consultar cualquier rol; un inspector solo puede consultar
     * técnicos de mantenimiento habilitados.</p>
     *
     * @param authenticatedUser usuario autenticado obtenido desde el sujeto del JWT
     * @param requestRole rol solicitado en la consulta
     * @throws UserAccessDeniedException si el usuario no tiene permiso para consultar el rol
     */
    private void validateActiveUsersByRoleAccess(
            User authenticatedUser,
            Role requestRole
    ) {
        if (authenticatedUser.getRole() == Role.ROLE_ADMINISTRATOR) {
            return;
        }

        boolean isInspectorRequestingMaintenanceTechnicians =
                authenticatedUser.getRole() == Role.ROLE_INSPECTOR
                        && requestRole == Role.ROLE_MAINTENANCE_TECHNICIAN;

        if (!isInspectorRequestingMaintenanceTechnicians) {
            throw new UserAccessDeniedException(
                    "El usuario autenticado no puede consultar usuarios habilitados con el rol solicitado."
            );
        }
    }

    /**
     * Comprueba que la actualización no retire el acceso administrativo al propio solicitante ni
     * deje al sistema sin administradores habilitados.
     *
     * @param authenticatedUser administrador autenticado que solicita el cambio
     * @param targetUser usuario cuyos datos se desean modificar
     * @param request datos administrativos solicitados
     * @throws AdministrativeAccountProtectionException si el cambio vulnera una regla de
     * protección administrativa
     */
    private void validateAdministrativeAccountUpdate(
            User authenticatedUser,
            User targetUser,
            UpdateUserRequest request
    ) {
        boolean keepsAdministratorEnabled =
                request.role() == Role.ROLE_ADMINISTRATOR && request.enabled();

        boolean isOwnAccount = authenticatedUser.getId().equals(targetUser.getId());

        if (isOwnAccount && !keepsAdministratorEnabled) {
            throw new AdministrativeAccountProtectionException(
                    "Un administrador no puede deshabilitarse ni cambiar su propio rol."
            );
        }

        boolean removesEnabledAdministrator =
                targetUser.getRole() == Role.ROLE_ADMINISTRATOR
                        && targetUser.isEnabled()
                        && !keepsAdministratorEnabled;

        if (removesEnabledAdministrator
                && userRepository.countByRoleAndEnabledTrue(Role.ROLE_ADMINISTRATOR) <= 1) {
            throw new AdministrativeAccountProtectionException(
                    "Debe permanecer al menos un administrador habilitado."
            );
        }
    }
}
