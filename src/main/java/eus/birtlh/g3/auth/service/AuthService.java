package eus.birtlh.g3.auth.service;

import eus.birtlh.g3.auth.config.JwtProperties;
import eus.birtlh.g3.auth.dto.AuthResponse;
import eus.birtlh.g3.auth.dto.LoginRequest;
import eus.birtlh.g3.auth.exception.LoginTemporarilyBlockedException;
import eus.birtlh.g3.auth.protection.LoginProtectionService;
import eus.birtlh.g3.user.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtEncodingException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

/**
 * Coordina la autenticación y la protección del inicio de sesión.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final LoginProtectionService loginProtectionService;

    /**
     * Inicia sesión con credenciales válidas para una combinación de correo electrónico y dirección IP sin bloqueo
     * vigente.
     *
     * <p>Registra los rechazos de autenticación y limpia el recuento después de emitir el token.</p>
     *
     * @param loginRequest  correo electrónico normalizado y contraseña introducida por el usuario
     * @param clientIp dirección IP del cliente
     * @return token de acceso JWT, su tipo y su validez en segundos
     * @throws LoginTemporarilyBlockedException si la combinación de correo electrónico e IP está bloqueada
     * @throws AuthenticationException          si las credenciales no son válidas o el usuario está
     *                                          deshabilitado
     * @throws IllegalStateException            si el gestor de autenticación devuelve un principal distinto de
     *                                          UserPrincipal
     * @throws JwtEncodingException             si no es posible generar el token para una autenticación válida
     */
    public AuthResponse login(@NonNull LoginRequest loginRequest, String clientIp) {
        Optional<Instant> blockedUntil = loginProtectionService.blockedUntil(loginRequest.email(), clientIp);

        if (blockedUntil.isPresent()) {
            throw new LoginTemporarilyBlockedException(blockedUntil.get());
        }

        // TODO: Acotar el try/catch a la llamada a authenticationManager.authenticate(...).
        try {
            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            loginRequest.email(),
                            loginRequest.password()
                    )
            );

            if (!(authentication.getPrincipal() instanceof UserPrincipal principal)) {
                throw new IllegalStateException("La autenticación no devolvió un usuario válido.");
            }

            String accessToken = jwtService.generateAccessToken(principal);

            AuthResponse authResponse = new AuthResponse(
                    accessToken,
                    "Bearer",
                    jwtProperties.accessTokenTtl().toSeconds()
            );

            loginProtectionService.registerSuccess(loginRequest.email(), clientIp);

            return authResponse;
        } catch (AuthenticationException exception) {
            // TODO: Excluir InternalAuthenticationServiceException del recuento y devolver 5xx desde
            //  GlobalExceptionHandler.
            loginProtectionService.registerFailure(loginRequest.email(), clientIp);
            throw exception;
        }
    }
}
