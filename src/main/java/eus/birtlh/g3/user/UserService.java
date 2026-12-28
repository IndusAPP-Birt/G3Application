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
import org.jspecify.annotations.NonNull;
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
 * Gestiona el alta, la consulta y la actualización de usuarios, incluido el restablecimiento
 * de contraseñas.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FunctionalCodeGenerator functionalCodeGenerator;

    /**
     * Obtiene el catálogo de roles de usuario.
     *
     * @return lista de roles disponibles con su código y descripción
     */
    public List<CatalogOptionResponse> getAllRoles() {
        return Arrays.stream(Role.values())
                .map(RoleMapper::toResponse)
                .toList();
    }

    // TODO: Extraer la conversión común de Page<User> a PageResponse<UserResponse>.

    /**
     * Obtiene una página de usuarios registrados, ordenada por ID descendente.
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de usuarios por página
     * @return página de usuarios registrados, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(int page, int size) {
        Page<User> users = userRepository.findAll(
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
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
     * Obtiene una página de usuarios cuyo código funcional contiene el texto indicado.
     *
     * <p>Recorta los espacios de los extremos del texto antes de buscar por coincidencia
     * parcial, sin distinguir entre mayúsculas y minúsculas.
     * Los resultados se ordenan por ID descendente.</p>
     *
     * @param page         número de página. La primera página es la 0.
     * @param size         número de usuarios por página
     * @param codeFragment texto de búsqueda del código funcional
     * @return página de usuarios coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsersByCode(
            int page,
            int size,
            @NonNull String codeFragment
    ) {
        Page<User> users = userRepository.findByUserCodeContainingIgnoreCase(
                codeFragment.strip(),
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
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
     * Obtiene una página de usuarios cuyo correo electrónico contiene el texto indicado.
     *
     * <p>Recorta los espacios de los extremos del texto antes de buscar por coincidencia
     * parcial, sin distinguir entre mayúsculas y minúsculas.
     * Los resultados se ordenan por ID descendente.</p>
     *
     * @param page          número de página. La primera página es la 0.
     * @param size          número de usuarios por página
     * @param emailFragment término parcial con el que filtrar el correo electrónico
     * @return página de usuarios coincidentes, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsersByEmail(
            int page,
            int size,
            @NonNull String emailFragment
    ) {
        Page<User> users = userRepository.findByEmailContainingIgnoreCase(
                emailFragment.strip().toLowerCase(Locale.ROOT),
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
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
     * Obtiene una página de usuarios según el estado de habilitación de su cuenta.
     *
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page    número de página. La primera página es la 0.
     * @param size    número de usuarios por página
     * @param enabled {@code true} para cuentas habilitadas y {@code false} para cuentas deshabilitadas
     * @return página de usuarios con el estado de habilitación indicado, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsersByEnabled(
            int page,
            int size,
            boolean enabled
    ) {
        Page<User> users = userRepository.findByEnabled(
                enabled,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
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
     * <p>Los resultados se ordenan por ID descendente.</p>
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de usuarios por página
     * @param role rol con el que filtrar los usuarios
     * @return página de usuarios con el rol indicado, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsersByRole(
            int page,
            int size,
            Role role
    ) {
        Page<User> users = userRepository.findByRole(
                role,
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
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
     * Obtiene un usuario por su ID.
     *
     * @param id ID del usuario solicitado
     * @return perfil del usuario encontrado
     * @throws UserNotFoundException si no existe un usuario con el ID indicado
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        "No existe un usuario con el ID " + id + "."
                ));

        return UserMapper.toResponse(user);
    }

    /**
     * Obtiene el perfil del usuario autenticado.
     *
     * @param email dirección de correo electrónico normalizada que figura como sujeto del JWT
     * @return perfil del usuario autenticado
     * @throws UserNotFoundException si no existe el usuario identificado por el JWT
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
     * Obtiene una página de usuarios habilitados con el rol solicitado.
     *
     * <p>Los administradores pueden consultar cualquier rol. Los inspectores solo pueden
     * consultar técnicos de mantenimiento habilitados para asignarlos a incidencias.
     * Los resultados se ordenan por ID descendente.</p>
     *
     * @param page                   número de página. La primera página es la 0.
     * @param size                   número de usuarios por página
     * @param role                   rol de los usuarios habilitados que se desea consultar
     * @param authenticatedUserEmail correo electrónico del usuario autenticado
     * @return página de usuarios habilitados con el rol indicado, que puede estar vacía
     * @throws UserNotFoundException     si no existe el usuario identificado por el token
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
                PageRequest.of(
                        page,
                        size,
                        Sort.by("id").descending()
                )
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
     * Crea un usuario habilitado y le asigna un código funcional.
     *
     * <p>Genera el hash de la contraseña antes de guardar el usuario.</p>
     *
     * @param createUserRequest datos del usuario que se crea
     * @return perfil del usuario creado
     * @throws EmailAlreadyInUseException si ya existe un usuario con el correo electrónico indicado
     */
    @Transactional
    public UserResponse createUser(@NonNull CreateUserRequest createUserRequest) {
        // TODO: Traducir a HTTP 409 las colisiones del índice único users_email_key
        //  al persistir el alta o la actualización de un usuario.
        if (userRepository.existsByEmail(createUserRequest.email())) {
            throw new EmailAlreadyInUseException(
                    "La dirección de correo electrónico " + createUserRequest.email() + " ya está en uso."
            );
        }

        String userCode = functionalCodeGenerator.generate(
                "USR",
                userRepository::existsByUserCode
        );

        User createdUser = userRepository.save(
                new User(
                        userCode,
                        createUserRequest.name(),
                        createUserRequest.lastName(),
                        createUserRequest.email(),
                        passwordEncoder.encode(createUserRequest.password()),
                        createUserRequest.role()
                )
        );

        return UserMapper.toResponse(createdUser);
    }

    /**
     * Actualiza los datos administrativos de un usuario, excepto su contraseña.
     *
     * <p>Comprueba que el correo electrónico no pertenezca a otro usuario y protege las cuentas
     * administrativas: el administrador autenticado no puede deshabilitarse ni cambiar su propio
     * rol, y debe permanecer al menos un administrador habilitado. Sincroniza los cambios
     * antes de construir el perfil de respuesta.</p>
     *
     * @param id                     ID del usuario que se actualiza
     * @param updateUserRequest      nombre, apellidos, correo electrónico, rol y estado de habilitación
     * @param authenticatedUserEmail correo electrónico incluido como sujeto del JWT administrativo
     * @return perfil actualizado del usuario
     * @throws UserNotFoundException                    si no existe el usuario indicado o el administrador autenticado
     * @throws EmailAlreadyInUseException               si el correo electrónico pertenece a otro usuario
     * @throws AdministrativeAccountProtectionException si el cambio vulnera la protección de las
     *                                                  cuentas administrativas
     */
    @Transactional
    public UserResponse updateUser(
            Long id,
            UpdateUserRequest updateUserRequest,
            String authenticatedUserEmail
    ) {
        User targetUser = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        "No existe un usuario con el ID " + id + "."
                ));

        User authenticatedUser = userRepository.findByEmail(authenticatedUserEmail)
                .orElseThrow(() -> new UserNotFoundException(
                        "Usuario autenticado no encontrado."
                ));

        validateAdministrativeAccountUpdate(authenticatedUser, targetUser, updateUserRequest);

        if (userRepository.existsByEmailAndIdNot(updateUserRequest.email(), id)) {
            throw new EmailAlreadyInUseException(
                    "La dirección de correo electrónico " + updateUserRequest.email() + " ya está en uso."
            );
        }

        targetUser.changeName(updateUserRequest.name());
        targetUser.changeLastName(updateUserRequest.lastName());
        targetUser.changeEmail(updateUserRequest.email());
        targetUser.changeRole(updateUserRequest.role());

        if (updateUserRequest.enabled()) {
            targetUser.enable();
        } else {
            targetUser.disable();
        }

        userRepository.flush();

        return UserMapper.toResponse(targetUser);
    }

    /**
     * Restablece la contraseña del usuario indicado.
     *
     * <p>Codifica la nueva contraseña antes de almacenarla y sincroniza la modificación para que
     * la respuesta incluya la fecha {@code updatedAt} actualizada.</p>
     *
     * @param id                       ID del usuario
     * @param resetUserPasswordRequest solicitud que contiene la nueva contraseña
     * @return perfil actualizado del usuario
     * @throws UserNotFoundException si no existe un usuario con el ID indicado
     */
    @Transactional
    public UserResponse resetUserPassword(
            Long id,
            @NonNull ResetUserPasswordRequest resetUserPasswordRequest
    ) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        "No existe un usuario con el ID " + id + "."
                ));

        user.changePasswordHash(passwordEncoder.encode(resetUserPasswordRequest.password()));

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
     * @param requestRole       rol solicitado en la consulta
     * @throws UserAccessDeniedException si el usuario no tiene permiso para consultar el rol
     */
    private void validateActiveUsersByRoleAccess(
            @NonNull User authenticatedUser,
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
     * @param targetUser        usuario cuyos datos se desean modificar
     * @param updateUserRequest datos administrativos solicitados
     * @throws AdministrativeAccountProtectionException si el cambio vulnera una regla de
     *                                                  protección administrativa
     */
    private void validateAdministrativeAccountUpdate(
            @NonNull User authenticatedUser,
            @NonNull User targetUser,
            @NonNull UpdateUserRequest updateUserRequest
    ) {
        boolean keepsAdministratorEnabled =
                updateUserRequest.role() == Role.ROLE_ADMINISTRATOR && updateUserRequest.enabled();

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

        // TODO: Coordinar el recuento y la actualización de administradores habilitados
        //  para que dos cambios concurrentes no puedan dejar el sistema sin ninguno.
        if (removesEnabledAdministrator
                && userRepository.countByRoleAndEnabledTrue(Role.ROLE_ADMINISTRATOR) <= 1) {
            throw new AdministrativeAccountProtectionException(
                    "Debe permanecer al menos un administrador habilitado."
            );
        }
    }
}
