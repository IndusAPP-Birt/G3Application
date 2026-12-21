package eus.birtlh.g3.user;

import eus.birtlh.g3.common.FunctionalCodeGenerator;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.user.dto.CreateUserRequest;
import eus.birtlh.g3.user.dto.ResetUserPasswordRequest;
import eus.birtlh.g3.user.dto.UpdateUserRequest;
import eus.birtlh.g3.user.dto.UserResponse;
import eus.birtlh.g3.user.exception.AdministrativeAccountProtectionException;
import eus.birtlh.g3.user.exception.EmailAlreadyInUseException;
import eus.birtlh.g3.user.exception.UserAccessDeniedException;
import eus.birtlh.g3.user.exception.UserNotFoundException;
import eus.birtlh.g3.user.mapper.UserMapper;
import eus.birtlh.g3.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static eus.birtlh.g3.user.Role.ROLE_MAINTENANCE_TECHNICIAN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final String CORREO_ADMINISTRADOR = "admin@example.com";
    private static final String CORREO_USUARIO = "usuario@example.com";
    private static final String HASH_DE_PRUEBA = "hash-de-prueba";
    private static final PageRequest PRIMERA_PAGINA = PageRequest.of(0, 20, Sort.by("id").descending());

    @Mock
    private UserRepository userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    private UserService userService;

    @BeforeEach
    void prepararServicio() {
        userService = new UserService(userRepository, passwordEncoder, new FunctionalCodeGenerator());
    }

    @Test
    @DisplayName("El alta genera el código funcional y guarda el hash de la contraseña")
    void crearUsuario_generaElCodigoFuncionalYGuardaElHashDeLaContrasena() {
        CreateUserRequest request = new CreateUserRequest(
                "Ane", "García", CORREO_USUARIO, "ClaveInicial123!", ROLE_INSPECTOR
        );
        when(userRepository.save(any(User.class))).thenAnswer(invocacion -> {
            User nuevo = invocacion.getArgument(0);
            ReflectionTestUtils.setField(nuevo, "id", 1L);
            return nuevo;
        });

        UserResponse perfil = userService.createUser(request);

        ArgumentCaptor<User> usuarioGuardado = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(usuarioGuardado.capture());
        String hash = usuarioGuardado.getValue().getPasswordHashForAuthentication();
        assertThat(hash).isNotEqualTo(request.password());
        assertThat(passwordEncoder.matches(request.password(), hash)).isTrue();
        assertThat(perfil.id()).isEqualTo(1L);
        assertThat(perfil.userCode()).matches("USR[0-9]{7}");
        assertThat(perfil.name()).isEqualTo(request.name());
        assertThat(perfil.lastName()).isEqualTo(request.lastName());
        assertThat(perfil.email()).isEqualTo(request.email());
        assertThat(perfil.role().code()).isEqualTo(ROLE_INSPECTOR.name());
        assertThat(perfil.enabled()).isTrue();
        verify(userRepository).existsByUserCode(perfil.userCode());
    }

    @Test
    @DisplayName("El alta rechaza un correo duplicado antes de guardar")
    void crearUsuario_rechazaElCorreoDuplicadoSinGuardar() {
        CreateUserRequest request = new CreateUserRequest(
                "Ane", null, CORREO_USUARIO, "ClaveInicial123!", ROLE_INSPECTOR
        );
        when(userRepository.existsByEmail(CORREO_USUARIO)).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(EmailAlreadyInUseException.class)
                .hasMessage("La dirección de correo electrónico " + CORREO_USUARIO + " ya está en uso.");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("La búsqueda por código recorta el fragmento y conserva los datos de paginación")
    void buscarUsuariosPorCodigo_recortaElFragmentoYConservaLaPaginacion() {
        User user = usuarioConId(2L, CORREO_USUARIO, ROLE_INSPECTOR);
        PageRequest solicitud = PageRequest.of(1, 1, Sort.by("id").descending());
        when(userRepository.findByUserCodeContainingIgnoreCase("usr000", solicitud))
                .thenReturn(new PageImpl<>(List.of(user), solicitud, 2));

        PageResponse<UserResponse> pagina = userService.getUsersByCode(1, 1, " usr000 ");

        assertThat(pagina.content()).containsExactly(UserMapper.toResponse(user));
        assertThat(pagina.page()).isEqualTo(1);
        assertThat(pagina.size()).isEqualTo(1);
        assertThat(pagina.totalElements()).isEqualTo(2);
        assertThat(pagina.totalPages()).isEqualTo(2);
    }

    @Test
    @DisplayName("La consulta por ID falla si el usuario no existe")
    void obtenerUsuarioPorId_fallaSiElUsuarioNoExiste() {
        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("No existe un usuario con el ID 99.");
    }

    @Test
    @DisplayName("La búsqueda por código devuelve una página vacía si no hay coincidencias")
    void buscarUsuariosPorCodigo_devuelveUnaPaginaVaciaSinCoincidencias() {
        when(userRepository.findByUserCodeContainingIgnoreCase("9999", PRIMERA_PAGINA))
                .thenReturn(Page.empty(PRIMERA_PAGINA));

        PageResponse<UserResponse> pagina = userService.getUsersByCode(0, 20, "9999");

        assertThat(pagina.content()).isEmpty();
        assertThat(pagina.totalElements()).isZero();
    }

    @Test
    @DisplayName("La consulta del perfil falla si el JWT no identifica una cuenta")
    void obtenerUsuarioAutenticado_fallaSiElSujetoDelJwtNoIdentificaUnaCuenta() {
        assertThatThrownBy(() -> userService.getAuthenticatedUser(CORREO_USUARIO))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("Usuario autenticado no encontrado.");
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(Role.class)
    @DisplayName("El administrador puede consultar usuarios habilitados de cualquier rol")
    void consultarHabilitadosPorRol_comoAdministrador_admiteCualquierRol(Role rolSolicitado) {
        User administrador = usuarioConId(1L, CORREO_ADMINISTRADOR, ROLE_ADMINISTRATOR);
        User resultado = usuarioConId(2L, CORREO_USUARIO, rolSolicitado);
        when(userRepository.findByEmail(CORREO_ADMINISTRADOR)).thenReturn(Optional.of(administrador));
        when(userRepository.findByRoleAndEnabledTrue(rolSolicitado, PRIMERA_PAGINA))
                .thenReturn(new PageImpl<>(List.of(resultado), PRIMERA_PAGINA, 1));

        PageResponse<UserResponse> pagina = userService.getActiveUsersByRole(0, 20, rolSolicitado, CORREO_ADMINISTRADOR);

        assertThat(pagina.content()).containsExactly(UserMapper.toResponse(resultado));
        assertThat(pagina.page()).isZero();
        assertThat(pagina.size()).isEqualTo(20);
        assertThat(pagina.totalElements()).isEqualTo(1);
        assertThat(pagina.totalPages()).isEqualTo(1);
    }

    @Test
    @DisplayName("El inspector puede consultar técnicos de mantenimiento habilitados")
    void consultarHabilitadosPorRol_comoInspector_admiteConsultarTecnicos() {
        User inspector = usuarioConId(1L, CORREO_USUARIO, ROLE_INSPECTOR);
        User tecnico = usuarioConId(2L, "tecnico@example.com", ROLE_MAINTENANCE_TECHNICIAN);
        when(userRepository.findByEmail(CORREO_USUARIO)).thenReturn(Optional.of(inspector));
        when(userRepository.findByRoleAndEnabledTrue(ROLE_MAINTENANCE_TECHNICIAN, PRIMERA_PAGINA))
                .thenReturn(new PageImpl<>(List.of(tecnico), PRIMERA_PAGINA, 1));

        PageResponse<UserResponse> pagina = userService.getActiveUsersByRole(
                0, 20, ROLE_MAINTENANCE_TECHNICIAN, CORREO_USUARIO
        );

        assertThat(pagina.content()).containsExactly(UserMapper.toResponse(tecnico));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = Role.class, names = {"ROLE_ADMINISTRATOR", "ROLE_INSPECTOR"})
    @DisplayName("El inspector no puede consultar usuarios habilitados de otros roles")
    void consultarHabilitadosPorRol_comoInspector_rechazaConsultarOtrosRoles(Role rolSolicitado) {
        User inspector = usuarioConId(1L, CORREO_USUARIO, ROLE_INSPECTOR);
        when(userRepository.findByEmail(CORREO_USUARIO)).thenReturn(Optional.of(inspector));

        assertThatThrownBy(() -> userService.getActiveUsersByRole(0, 20, rolSolicitado, CORREO_USUARIO))
                .isInstanceOf(UserAccessDeniedException.class)
                .hasMessage("El usuario autenticado no puede consultar usuarios habilitados con el rol solicitado.");
        verify(userRepository, never()).findByRoleAndEnabledTrue(any(), any());
    }

    @Test
    @DisplayName("La actualización modifica el perfil y conserva el código funcional y la contraseña")
    void actualizarUsuario_modificaElPerfilYConservaElCodigoYLaContrasena() {
        User user = usuarioConId(2L, CORREO_USUARIO, ROLE_INSPECTOR);
        prepararActualizacionPorAdministrador(user);
        UpdateUserRequest request = new UpdateUserRequest(
                "Leire", "López", "leire@example.com", ROLE_MAINTENANCE_TECHNICIAN, false
        );

        UserResponse perfil = userService.updateUser(user.getId(), request, CORREO_ADMINISTRADOR);

        assertThat(perfil.id()).isEqualTo(user.getId());
        assertThat(perfil.userCode()).isEqualTo("USR0000002");
        assertThat(perfil.name()).isEqualTo(request.name());
        assertThat(perfil.lastName()).isEqualTo(request.lastName());
        assertThat(perfil.email()).isEqualTo(request.email());
        assertThat(perfil.role().code()).isEqualTo(ROLE_MAINTENANCE_TECHNICIAN.name());
        assertThat(perfil.enabled()).isFalse();
        assertThat(user.getPasswordHashForAuthentication()).isEqualTo(HASH_DE_PRUEBA);
        verify(userRepository).flush();
    }

    @Test
    @DisplayName("La actualización permite conservar el correo del usuario")
    void actualizarUsuario_admiteConservarElCorreoPropio() {
        User user = usuarioConId(2L, CORREO_USUARIO, ROLE_INSPECTOR);
        prepararActualizacionPorAdministrador(user);
        UpdateUserRequest request = new UpdateUserRequest("Ane", "García", CORREO_USUARIO, ROLE_INSPECTOR, true);

        UserResponse perfil = userService.updateUser(user.getId(), request, CORREO_ADMINISTRADOR);

        assertThat(perfil.email()).isEqualTo(CORREO_USUARIO);
        verify(userRepository).existsByEmailAndIdNot(CORREO_USUARIO, user.getId());
        verify(userRepository).flush();
    }

    @Test
    @DisplayName("La actualización rechaza el correo de otro usuario y conserva los datos")
    void actualizarUsuario_rechazaElCorreoDeOtroUsuarioSinModificarLosDatos() {
        User user = usuarioConId(2L, CORREO_USUARIO, ROLE_INSPECTOR);
        prepararActualizacionPorAdministrador(user);
        UserResponse perfilAnterior = UserMapper.toResponse(user);
        String correoOcupado = "ocupado@example.com";
        UpdateUserRequest request = new UpdateUserRequest("Leire", "López", correoOcupado, ROLE_INSPECTOR, false);
        when(userRepository.existsByEmailAndIdNot(correoOcupado, user.getId())).thenReturn(true);

        assertThatThrownBy(() -> userService.updateUser(user.getId(), request, CORREO_ADMINISTRADOR))
                .isInstanceOf(EmailAlreadyInUseException.class)
                .hasMessage("La dirección de correo electrónico " + correoOcupado + " ya está en uso.");
        comprobarQueNoSeActualizo(user, perfilAnterior);
    }

    @Test
    @DisplayName("La actualización falla si el usuario o el solicitante no existen")
    void actualizarUsuario_fallaSiNoExisteElUsuarioOSuSolicitante() {
        UpdateUserRequest request = new UpdateUserRequest("Leire", null, CORREO_USUARIO, ROLE_INSPECTOR, true);

        assertThatThrownBy(() -> userService.updateUser(99L, request, CORREO_ADMINISTRADOR))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("No existe un usuario con el ID 99.");

        User user = usuarioConId(2L, CORREO_USUARIO, ROLE_INSPECTOR);
        UserResponse perfilAnterior = UserMapper.toResponse(user);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.updateUser(user.getId(), request, CORREO_ADMINISTRADOR))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("Usuario autenticado no encontrado.");
        comprobarQueNoSeActualizo(user, perfilAnterior);
    }

    @Test
    @DisplayName("Un administrador no puede deshabilitar su propia cuenta")
    void actualizarUsuario_impideQueUnAdministradorSeDeshabilite() {
        User administrador = usuarioConId(1L, CORREO_ADMINISTRADOR, ROLE_ADMINISTRATOR);
        when(userRepository.findById(administrador.getId())).thenReturn(Optional.of(administrador));
        when(userRepository.findByEmail(CORREO_ADMINISTRADOR)).thenReturn(Optional.of(administrador));
        UserResponse perfilAnterior = UserMapper.toResponse(administrador);
        UpdateUserRequest request = new UpdateUserRequest("Ane", null, CORREO_ADMINISTRADOR, ROLE_ADMINISTRATOR, false);

        assertThatThrownBy(() -> userService.updateUser(administrador.getId(), request, CORREO_ADMINISTRADOR))
                .isInstanceOf(AdministrativeAccountProtectionException.class)
                .hasMessage("Un administrador no puede deshabilitarse ni cambiar su propio rol.");
        comprobarQueNoSeActualizo(administrador, perfilAnterior);
    }

    @Test
    @DisplayName("Un administrador no puede cambiar su propio rol")
    void actualizarUsuario_impideQueUnAdministradorCambieSuPropioRol() {
        User administrador = usuarioConId(1L, CORREO_ADMINISTRADOR, ROLE_ADMINISTRATOR);
        when(userRepository.findById(administrador.getId())).thenReturn(Optional.of(administrador));
        when(userRepository.findByEmail(CORREO_ADMINISTRADOR)).thenReturn(Optional.of(administrador));
        UserResponse perfilAnterior = UserMapper.toResponse(administrador);
        UpdateUserRequest request = new UpdateUserRequest("Ane", null, CORREO_ADMINISTRADOR, ROLE_INSPECTOR, true);

        assertThatThrownBy(() -> userService.updateUser(administrador.getId(), request, CORREO_ADMINISTRADOR))
                .isInstanceOf(AdministrativeAccountProtectionException.class)
                .hasMessage("Un administrador no puede deshabilitarse ni cambiar su propio rol.");
        comprobarQueNoSeActualizo(administrador, perfilAnterior);
    }

    @ValueSource(booleans = {true, false})
    @ParameterizedTest(name = "La cuenta queda habilitada: {0}")
    @DisplayName("La actualización protege al último administrador habilitado")
    void actualizarUsuario_protegeAlUltimoAdministradorHabilitado(boolean habilitado) {
        User solicitante = usuarioConId(1L, CORREO_ADMINISTRADOR, ROLE_ADMINISTRATOR);
        solicitante.disable();
        User ultimoAdministrador = usuarioConId(2L, CORREO_USUARIO, ROLE_ADMINISTRATOR);
        when(userRepository.findById(ultimoAdministrador.getId())).thenReturn(Optional.of(ultimoAdministrador));
        when(userRepository.findByEmail(CORREO_ADMINISTRADOR)).thenReturn(Optional.of(solicitante));
        when(userRepository.countByRoleAndEnabledTrue(ROLE_ADMINISTRATOR)).thenReturn(1L);
        UserResponse perfilAnterior = UserMapper.toResponse(ultimoAdministrador);
        Role rolSolicitado = habilitado ? ROLE_INSPECTOR : ROLE_ADMINISTRATOR;
        UpdateUserRequest request = new UpdateUserRequest("Ane", null, CORREO_USUARIO, rolSolicitado, habilitado);

        assertThatThrownBy(() -> userService.updateUser(ultimoAdministrador.getId(), request, CORREO_ADMINISTRADOR))
                .isInstanceOf(AdministrativeAccountProtectionException.class)
                .hasMessage("Debe permanecer al menos un administrador habilitado.");
        comprobarQueNoSeActualizo(ultimoAdministrador, perfilAnterior);
    }

    @Test
    @DisplayName("Se puede deshabilitar a otro administrador si queda uno habilitado")
    void actualizarUsuario_admiteModificarAOtroAdministradorSiQuedaUnoHabilitado() {
        User administrador = usuarioConId(2L, CORREO_USUARIO, ROLE_ADMINISTRATOR);
        prepararActualizacionPorAdministrador(administrador);
        when(userRepository.countByRoleAndEnabledTrue(ROLE_ADMINISTRATOR)).thenReturn(2L);
        UpdateUserRequest request = new UpdateUserRequest("Ane", null, CORREO_USUARIO, ROLE_ADMINISTRATOR, false);

        UserResponse perfil = userService.updateUser(administrador.getId(), request, CORREO_ADMINISTRADOR);

        assertThat(perfil.role().code()).isEqualTo(ROLE_ADMINISTRATOR.name());
        assertThat(perfil.enabled()).isFalse();
        verify(userRepository).flush();
    }

    @Test
    @DisplayName("El restablecimiento cambia la contraseña y conserva el perfil")
    void restablecerContrasena_sustituyeElHashYConservaElPerfil() {
        User user = usuarioConId(2L, CORREO_USUARIO, ROLE_INSPECTOR);
        String passwordAnterior = "ClaveAnterior123!";
        String passwordNuevo = "ClaveNueva456!";
        user.changePasswordHash(passwordEncoder.encode(passwordAnterior));
        UserResponse perfilAnterior = UserMapper.toResponse(user);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        UserResponse perfil = userService.resetUserPassword(
                user.getId(), new ResetUserPasswordRequest(passwordNuevo)
        );

        assertThat(passwordEncoder.matches(passwordNuevo, user.getPasswordHashForAuthentication())).isTrue();
        assertThat(passwordEncoder.matches(passwordAnterior, user.getPasswordHashForAuthentication())).isFalse();
        assertThat(perfil).isEqualTo(perfilAnterior);
        verify(userRepository).flush();
    }

    @Test
    @DisplayName("El restablecimiento falla si el usuario no existe")
    void restablecerContrasena_fallaSiElUsuarioNoExiste() {
        assertThatThrownBy(() -> userService.resetUserPassword(99L, new ResetUserPasswordRequest("ClaveNueva456!")))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("No existe un usuario con el ID 99.");
        verify(userRepository, never()).flush();
    }

    private User usuarioConId(long id, String correo, Role rol) {
        User user = new User("USR000000" + id, "Nombre", null, correo, HASH_DE_PRUEBA, rol);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private void prepararActualizacionPorAdministrador(User user) {
        User administrador = usuarioConId(1L, CORREO_ADMINISTRADOR, ROLE_ADMINISTRATOR);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userRepository.findByEmail(CORREO_ADMINISTRADOR)).thenReturn(Optional.of(administrador));
    }

    private void comprobarQueNoSeActualizo(User user, UserResponse perfilAnterior) {
        assertThat(UserMapper.toResponse(user)).isEqualTo(perfilAnterior);
        assertThat(user.getPasswordHashForAuthentication()).isEqualTo(HASH_DE_PRUEBA);
        verify(userRepository, never()).flush();
    }
}
