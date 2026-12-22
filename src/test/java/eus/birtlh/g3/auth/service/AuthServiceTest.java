package eus.birtlh.g3.auth.service;

import eus.birtlh.g3.auth.config.JwtProperties;
import eus.birtlh.g3.auth.dto.AuthResponse;
import eus.birtlh.g3.auth.dto.LoginRequest;
import eus.birtlh.g3.auth.exception.LoginTemporarilyBlockedException;
import eus.birtlh.g3.auth.protection.LoginProtectionService;
import eus.birtlh.g3.user.UserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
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
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String IP = "192.0.2.10";
    private static final LoginRequest SOLICITUD = new LoginRequest("  ANE@EXAMPLE.COM  ", "  Clave123!  ");
    private static final JwtProperties PROPIEDADES = new JwtProperties("clave-de-prueba", "g3-test", Duration.ofSeconds(95));

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private UserPrincipal principal;
    @Mock
    private LoginProtectionService loginProtectionService;

    @Test
    @DisplayName("El gestor de autenticación recibe el correo normalizado y la contraseña original")
    void iniciarSesion_autenticaConElCorreoNormalizadoYLaContrasenaRecibida() {
        prepararAutenticacion();
        when(jwtService.generateAccessToken(principal)).thenReturn("token-de-prueba");

        servicio().login(SOLICITUD, IP);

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

        AuthResponse respuesta = servicio().login(SOLICITUD, IP);

        assertThat(respuesta).isEqualTo(new AuthResponse("token-de-prueba", "Bearer", 95));
        verify(jwtService).generateAccessToken(principal);
    }

    @Test
    @DisplayName("El servicio comprueba el bloqueo primero y reinicia el recuento tras emitir el token")
    void iniciarSesion_correctoLimpiaElRecuentoDelCorreoYLaIp() {
        prepararAutenticacion();
        when(jwtService.generateAccessToken(principal)).thenReturn("token-de-prueba");

        servicio().login(SOLICITUD, IP);

        InOrder orden = inOrder(loginProtectionService, authenticationManager, jwtService);
        orden.verify(loginProtectionService).blockedUntil(SOLICITUD.email(), IP);
        orden.verify(authenticationManager).authenticate(any(Authentication.class));
        orden.verify(jwtService).generateAccessToken(principal);
        orden.verify(loginProtectionService).registerSuccess(SOLICITUD.email(), IP);
        verifyNoMoreInteractions(loginProtectionService);
    }

    @Test
    @DisplayName("Un bloqueo vigente impide comprobar las credenciales y actualizar el recuento")
    void iniciarSesion_conBloqueoVigente_noAutenticaNiActualizaLosIntentos() {
        Instant fin = Instant.now().plusSeconds(120);
        when(loginProtectionService.blockedUntil(SOLICITUD.email(), IP)).thenReturn(Optional.of(fin));

        assertThatThrownBy(() -> servicio().login(SOLICITUD, IP))
                .isInstanceOfSatisfying(LoginTemporarilyBlockedException.class,
                        error -> assertThat(error.getBlockedUntil()).isEqualTo(fin));
        verify(loginProtectionService).blockedUntil(SOLICITUD.email(), IP);
        verifyNoMoreInteractions(loginProtectionService);
        verifyNoInteractions(authenticationManager, jwtService);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rechazosDeCredenciales")
    @DisplayName("Un rechazo de credenciales registra el fallo y se propaga sin emitir un token")
    void iniciarSesion_siSeRechazanLasCredenciales_registraElFalloYNoEmiteUnToken(String caso, AuthenticationException error) {
        when(authenticationManager.authenticate(any(Authentication.class))).thenThrow(error);

        assertThatThrownBy(() -> servicio().login(SOLICITUD, IP)).isSameAs(error);
        InOrder orden = inOrder(loginProtectionService, authenticationManager);
        orden.verify(loginProtectionService).blockedUntil(SOLICITUD.email(), IP);
        orden.verify(authenticationManager).authenticate(any(Authentication.class));
        orden.verify(loginProtectionService).registerFailure(SOLICITUD.email(), IP);
        verifyNoMoreInteractions(loginProtectionService);
        verifyNoInteractions(jwtService);
    }

    @Test
    @DisplayName("El servicio propaga el error si falla la emisión del token")
    void iniciarSesion_siFallaLaEmisionDelToken_propagaElErrorYConservaElRecuento() {
        prepararAutenticacion();
        JwtEncodingException error = new JwtEncodingException("Error de emisión de prueba");
        when(jwtService.generateAccessToken(principal)).thenThrow(error);

        assertThatThrownBy(() -> servicio().login(SOLICITUD, IP)).isSameAs(error);
        verify(loginProtectionService).blockedUntil(SOLICITUD.email(), IP);
        verifyNoMoreInteractions(loginProtectionService);
    }

    private void prepararAutenticacion() {
        Authentication autenticada = UsernamePasswordAuthenticationToken.authenticated(principal, null, List.of());
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(autenticada);
    }

    private AuthService servicio() {
        return new AuthService(authenticationManager, jwtService, PROPIEDADES, loginProtectionService);
    }

    private static Stream<Arguments> rechazosDeCredenciales() {
        return Stream.of(
                arguments("Cuenta inexistente", new UsernameNotFoundException("Cuenta inexistente")),
                arguments("Contraseña incorrecta", new BadCredentialsException("Contraseña incorrecta")),
                arguments("Cuenta deshabilitada", new DisabledException("Cuenta deshabilitada"))
        );
    }
}
