package eus.birtlh.g3.user;

import eus.birtlh.g3.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserSecurityDetailsServiceTest {

    private static final String CORREO_USUARIO = "usuario@example.com";
    private static final String HASH_DE_PRUEBA = "hash-de-prueba";

    @Mock
    private UserRepository userRepository;

    @ParameterizedTest(name = "{0}, cuenta habilitada: {1}")
    @CsvSource({
            "ROLE_ADMINISTRATOR, true",
            "ROLE_INSPECTOR, true",
            "ROLE_MAINTENANCE_TECHNICIAN, true",
            "ROLE_INSPECTOR, false"
    })
    @DisplayName("El principal refleja el correo, el rol y el estado de habilitación")
    void cargarUsuario_devuelveUnPrincipalConSuCorreoRolYEstadoDeHabilitacion(Role rol, boolean habilitado) {
        User user = new User("USR0000001", "Ane", null, CORREO_USUARIO, HASH_DE_PRUEBA, rol);
        ReflectionTestUtils.setField(user, "id", 1L);
        if (!habilitado) {
            user.disable();
        }
        when(userRepository.findByEmail(CORREO_USUARIO)).thenReturn(Optional.of(user));
        UserSecurityDetailsService service = new UserSecurityDetailsService(userRepository);

        UserDetails details = service.loadUserByUsername(CORREO_USUARIO);

        assertThat(details).isInstanceOfSatisfying(UserPrincipal.class, principal -> {
            assertThat(principal.getId()).isEqualTo(1L);
            assertThat(principal.getUsername()).isEqualTo(CORREO_USUARIO);
            assertThat(principal.getPassword()).isEqualTo(HASH_DE_PRUEBA);
            assertThat(principal.getRole()).isEqualTo(rol);
            assertThat(principal.getAuthorities())
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly(rol.name());
            assertThat(principal.isEnabled()).isEqualTo(habilitado);
        });
    }

    @Test
    @DisplayName("Una cuenta inexistente produce un error genérico de credenciales")
    void cargarUsuario_siLaCuentaNoExiste_devuelveUnErrorGenericoDeCredenciales() {
        when(userRepository.findByEmail(CORREO_USUARIO)).thenReturn(Optional.empty());
        UserSecurityDetailsService service = new UserSecurityDetailsService(userRepository);

        assertThatThrownBy(() -> service.loadUserByUsername(CORREO_USUARIO))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("Credenciales no válidas.");
    }
}
