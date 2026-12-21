package eus.birtlh.g3.auth.controller;

import eus.birtlh.g3.auth.config.JwtRolesConverter;
import eus.birtlh.g3.auth.dto.AuthResponse;
import eus.birtlh.g3.auth.dto.LoginRequest;
import eus.birtlh.g3.auth.protection.LoginProtectionService;
import eus.birtlh.g3.auth.security.RestAccessDeniedHandler;
import eus.birtlh.g3.auth.security.RestAuthenticationEntryPoint;
import eus.birtlh.g3.auth.service.AuthService;
import eus.birtlh.g3.config.SecurityConfig;
import eus.birtlh.g3.user.UserSecurityDetailsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncodingException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtRolesConverter.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
class AuthControllerTest {

    private static final String LOGIN = "/api/auth/login";
    private static final String CORREO = "ane@example.com";
    private static final String IP_REMOTA = "192.0.2.10";
    private static final String IP_CLOUDFLARE = "198.51.100.10";
    private static final String JSON_VALIDO = """
            {"email":"  ANE@EXAMPLE.COM  ","password":"Clave123!"}
            """;
    private static final LoginRequest SOLICITUD = new LoginRequest(CORREO, "Clave123!");
    private static final AuthResponse TOKEN = new AuthResponse("token-de-prueba", "Bearer", 900);

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private AuthService authService;
    @MockitoBean
    private LoginProtectionService loginProtectionService;
    @MockitoBean
    private JwtDecoder jwtDecoder;
    @MockitoBean
    private UserSecurityDetailsService userSecurityDetailsService;

    @Test
    @DisplayName("El login es público y devuelve el token, su tipo y su validez")
    void iniciarSesion_sinTokenDevuelveElTokenElTipoYLaValidez() throws Exception {
        when(authService.login(SOLICITUD)).thenReturn(TOKEN);

        mockMvc.perform(login(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Inicio de sesión correcto."))
                .andExpect(jsonPath("$.data.accessToken").value("token-de-prueba"))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.expiresIn").value(900))
                .andExpect(jsonPath("$.timestamp").exists());
        verifyNoInteractions(jwtDecoder);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cuerposInvalidos")
    @DisplayName("Un cuerpo inválido devuelve 400 sin consultar ni actualizar los intentos")
    void iniciarSesion_rechazaUnCuerpoInvalidoAntesDeAutenticarORegistrarIntentos(
            String caso, String cuerpo, String campo, String mensaje
    ) throws Exception {
        ResultActions resultado = mockMvc.perform(login(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(mensaje));
        if (campo == null) {
            resultado.andExpect(jsonPath("$.errors").isEmpty());
        } else {
            resultado.andExpect(jsonPath("$.errors." + campo).isArray());
        }
        verifyNoInteractions(authService, loginProtectionService);
    }

    @Test
    @DisplayName("El controlador utiliza la IP proporcionada por Cloudflare cuando la cabecera contiene texto")
    void iniciarSesion_usaLaIpDeCloudflareCuandoLaCabeceraContieneTexto() throws Exception {
        when(authService.login(SOLICITUD)).thenReturn(TOKEN);

        mockMvc.perform(login(JSON_VALIDO).header("CF-Connecting-IP", IP_CLOUDFLARE))
                .andExpect(status().isOk());

        verify(loginProtectionService).blockedUntil(CORREO, IP_CLOUDFLARE);
        verify(loginProtectionService).registerSuccess(CORREO, IP_CLOUDFLARE);
        verify(loginProtectionService, never()).blockedUntil(CORREO, IP_REMOTA);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "   ")
    @DisplayName("El controlador utiliza la dirección remota si la cabecera no aporta una IP")
    void iniciarSesion_usaLaDireccionRemotaSiLaCabeceraFaltaOEstaEnBlanco(String cabeceraIp) throws Exception {
        when(authService.login(SOLICITUD)).thenReturn(TOKEN);
        MockHttpServletRequestBuilder peticion = login(JSON_VALIDO);
        if (cabeceraIp != null) {
            peticion.header("CF-Connecting-IP", cabeceraIp);
        }

        mockMvc.perform(peticion).andExpect(status().isOk());

        verify(loginProtectionService).blockedUntil(CORREO, IP_REMOTA);
        verify(loginProtectionService).registerSuccess(CORREO, IP_REMOTA);
    }

    @Test
    @DisplayName("El controlador comprueba el bloqueo antes de autenticar y reinicia el recuento tras el éxito")
    void iniciarSesion_correctoLimpiaElRecuentoDelCorreoYLaIp() throws Exception {
        when(authService.login(SOLICITUD)).thenReturn(TOKEN);

        mockMvc.perform(login(JSON_VALIDO)).andExpect(status().isOk());

        InOrder orden = inOrder(loginProtectionService, authService);
        orden.verify(loginProtectionService).blockedUntil(CORREO, IP_REMOTA);
        orden.verify(authService).login(SOLICITUD);
        orden.verify(loginProtectionService).registerSuccess(CORREO, IP_REMOTA);
        verifyNoMoreInteractions(loginProtectionService);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rechazosDeCredenciales")
    @DisplayName("El rechazo registra un intento fallido y devuelve el mismo mensaje para todas las causas")
    void iniciarSesion_conCredencialesInvalidasRegistraElFalloYDevuelveUn401Generico(
            String caso, AuthenticationException error
    ) throws Exception {
        when(authService.login(SOLICITUD)).thenThrow(error);

        mockMvc.perform(login(JSON_VALIDO))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Credenciales no válidas."))
                .andExpect(jsonPath("$.errors").isEmpty())
                .andExpect(jsonPath("$.data.accessToken").doesNotHaveJsonPath());
        InOrder orden = inOrder(loginProtectionService, authService);
        orden.verify(loginProtectionService).blockedUntil(CORREO, IP_REMOTA);
        orden.verify(authService).login(SOLICITUD);
        orden.verify(loginProtectionService).registerFailure(CORREO, IP_REMOTA);
        verifyNoMoreInteractions(loginProtectionService);
    }

    @ParameterizedTest(name = "El bloqueo vence durante la respuesta: {0}")
    @ValueSource(booleans = {false, true})
    @DisplayName("El bloqueo devuelve 429 y Retry-After sin comprobar las credenciales")
    void iniciarSesion_conBloqueoVigenteDevuelve429YRetryAfterSinAutenticar(boolean vencidoAlResponder) throws Exception {
        Instant fin = vencidoAlResponder ? Instant.EPOCH : Instant.now().plusMillis(30_500);
        when(loginProtectionService.blockedUntil(CORREO, IP_REMOTA)).thenReturn(Optional.of(fin));
        Instant antes = Instant.now();

        MvcResult resultado = mockMvc.perform(login(JSON_VALIDO))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER))
                .andExpect(jsonPath("$.message").value("Demasiados intentos de inicio de sesión. Inténtelo de nuevo más tarde."))
                .andExpect(jsonPath("$.errors").isEmpty())
                .andReturn();

        Instant despues = Instant.now();
        long segundos = Long.parseLong(resultado.getResponse().getHeader(HttpHeaders.RETRY_AFTER));
        assertThat(segundos).isBetween(segundosRestantes(despues, fin), segundosRestantes(antes, fin));
        verify(loginProtectionService).blockedUntil(CORREO, IP_REMOTA);
        verifyNoMoreInteractions(loginProtectionService);
        verifyNoInteractions(authService);
    }

    @Test
    @DisplayName("Un error de emisión devuelve 500 sin registrar éxito ni fallo de credenciales")
    void iniciarSesion_siFallaLaEmisionDelTokenDevuelve500YConservaElRecuento() throws Exception {
        when(authService.login(SOLICITUD)).thenThrow(new JwtEncodingException("Detalle interno de prueba"));

        mockMvc.perform(login(JSON_VALIDO))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Error interno del servidor."))
                .andExpect(jsonPath("$.errors").isEmpty());
        verify(loginProtectionService).blockedUntil(CORREO, IP_REMOTA);
        verifyNoMoreInteractions(loginProtectionService);
    }

    private static Stream<Arguments> cuerposInvalidos() {
        String datosInvalidos = "La solicitud contiene datos inválidos.";
        return Stream.of(
                arguments("Correo omitido", """
                        {"password":"Clave123!"}
                        """, "email", datosInvalidos),
                arguments("Correo con formato inválido", """
                        {"email":"ane.example.com","password":"Clave123!"}
                        """, "email", datosInvalidos),
                arguments("Contraseña en blanco", """
                        {"email":"ane@example.com","password":"   "}
                        """, "password", datosInvalidos),
                arguments("JSON inválido", "{", null, "El cuerpo de la solicitud no tiene un formato válido.")
        );
    }

    private static Stream<Arguments> rechazosDeCredenciales() {
        return Stream.of(
                arguments("Cuenta inexistente", new UsernameNotFoundException("Cuenta inexistente")),
                arguments("Contraseña incorrecta", new BadCredentialsException("Contraseña incorrecta")),
                arguments("Cuenta deshabilitada", new DisabledException("Cuenta deshabilitada"))
        );
    }

    private static MockHttpServletRequestBuilder login(String cuerpo) {
        return post(LOGIN).contentType(MediaType.APPLICATION_JSON).content(cuerpo).with(peticion -> {
            peticion.setRemoteAddr(IP_REMOTA);
            return peticion;
        });
    }

    private static long segundosRestantes(Instant desde, Instant hasta) {
        return Math.max(1L, (Duration.between(desde, hasta).toMillis() + 999) / 1_000);
    }
}
