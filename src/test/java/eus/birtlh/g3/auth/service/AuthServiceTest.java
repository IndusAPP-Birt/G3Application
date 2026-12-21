package eus.birtlh.g3.auth.service;

import eus.birtlh.g3.auth.config.JwtProperties;
import eus.birtlh.g3.auth.dto.AuthResponse;
import eus.birtlh.g3.auth.dto.LoginRequest;
import eus.birtlh.g3.user.UserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.JwtEncodingException;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final LoginRequest SOLICITUD = new LoginRequest("  ANE@EXAMPLE.COM  ", "  Clave123!  ");
    private static final JwtProperties PROPIEDADES = new JwtProperties("clave-de-prueba", "g3-test", Duration.ofSeconds(95));

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private UserPrincipal principal;

    @Test
    @DisplayName("El gestor de autenticación recibe el correo normalizado y la contraseña original")
    void iniciarSesion_autenticaConElCorreoNormalizadoYLaContrasenaRecibida() {
        prepararAutenticacion();
        when(jwtService.generateAccessToken(principal)).thenReturn("token-de-prueba");

        servicio().login(SOLICITUD);

        ArgumentCaptor<Authentication> entrada = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(entrada.capture());
        assertThat(entrada.getValue().getPrincipal()).isEqualTo("ane@example.com");
        assertThat(entrada.getValue().getCredentials()).isEqualTo("  Clave123!  ");
        assertThat(entrada.getValue().isAuthenticated()).isFalse();
    }

    @Test
    @DisplayName("El servicio emite el token para el principal autenticado y devuelve su validez en segundos")
    void iniciarSesion_emiteElTokenParaElPrincipalAutenticadoYDevuelveSuValidezEnSegundos() {
        prepararAutenticacion();
        when(jwtService.generateAccessToken(principal)).thenReturn("token-de-prueba");

        AuthResponse respuesta = servicio().login(SOLICITUD);

        assertThat(respuesta).isEqualTo(new AuthResponse("token-de-prueba", "Bearer", 95));
        verify(jwtService).generateAccessToken(principal);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rechazosDeCredenciales")
    @DisplayName("Un rechazo de credenciales llega al controlador sin emitir un token")
    void iniciarSesion_siSeRechazanLasCredenciales_noEmiteUnToken(String caso, AuthenticationException error) {
        when(authenticationManager.authenticate(any(Authentication.class))).thenThrow(error);

        assertThatThrownBy(() -> servicio().login(SOLICITUD)).isSameAs(error);
        verifyNoInteractions(jwtService);
    }

    @Test
    @DisplayName("El servicio propaga el error si falla la emisión del token")
    void iniciarSesion_siFallaLaEmisionDelToken_propagaElError() {
        prepararAutenticacion();
        JwtEncodingException error = new JwtEncodingException("Error de emisión de prueba");
        when(jwtService.generateAccessToken(principal)).thenThrow(error);

        assertThatThrownBy(() -> servicio().login(SOLICITUD)).isSameAs(error);
    }

    private void prepararAutenticacion() {
        Authentication autenticada = UsernamePasswordAuthenticationToken.authenticated(principal, null, List.of());
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(autenticada);
    }

    private AuthService servicio() {
        return new AuthService(authenticationManager, jwtService, PROPIEDADES);
    }

    private static Stream<Arguments> rechazosDeCredenciales() {
        return Stream.of(
                arguments("Cuenta inexistente", new UsernameNotFoundException("Cuenta inexistente")),
                arguments("Contraseña incorrecta", new BadCredentialsException("Contraseña incorrecta")),
                arguments("Cuenta deshabilitada", new DisabledException("Cuenta deshabilitada"))
        );
    }
}
