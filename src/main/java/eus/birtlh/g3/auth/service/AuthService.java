package eus.birtlh.g3.auth.service;

import eus.birtlh.g3.auth.config.JwtProperties;
import eus.birtlh.g3.auth.dto.AuthResponse;
import eus.birtlh.g3.auth.dto.LoginRequest;
import eus.birtlh.g3.user.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtEncodingException;
import org.springframework.stereotype.Service;

/**
 * Autentica usuarios mediante correo electrónico y contraseña.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    /**
     * Comprueba las credenciales con Spring Security y emite un token de acceso si son válidas.
     *
     * @param request correo electrónico normalizado y contraseña introducida por el usuario
     * @return token de acceso JWT, su tipo y su validez en segundos
     * @throws AuthenticationException si las credenciales no son válidas o el usuario está
     *                                 deshabilitado
     * @throws JwtEncodingException    si no es posible generar el token para una autenticación válida
     */
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        request.email(),
                        request.password()
                )
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        String accessToken = jwtService.generateAccessToken(principal);

        return new AuthResponse(
                accessToken,
                "Bearer",
                jwtProperties.accessTokenTtl().toSeconds()
        );
    }
}
