package eus.birtlh.g3.auth.controller;

import eus.birtlh.g3.auth.dto.AuthResponse;
import eus.birtlh.g3.auth.dto.LoginRequest;
import eus.birtlh.g3.auth.exception.LoginTemporarilyBlockedException;
import eus.birtlh.g3.auth.protection.LoginProtectionService;
import eus.birtlh.g3.auth.service.AuthService;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST de inicio de sesión.
 */
@Tag(
        name = "Autenticación",
        description = "Inicio de sesión mediante correo electrónico y contraseña."
)
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final LoginProtectionService loginProtectionService;

    /**
     * Inicia sesión con correo electrónico y contraseña.
     *
     * <p>Comprueba el bloqueo por combinación de correo electrónico y dirección IP antes
     * de autenticar las credenciales.</p>
     *
     * @param request            correo electrónico y contraseña del usuario
     * @param httpServletRequest petición HTTP de la que se obtiene la dirección IP del cliente
     * @return respuesta HTTP 200 con el token de acceso, su tipo y su validez en segundos
     * @throws LoginTemporarilyBlockedException                             si la combinación de correo electrónico y dirección IP
     *                                                                      está bloqueada
     * @throws AuthenticationException                                      si se rechazan las credenciales
     * @throws org.springframework.security.oauth2.jwt.JwtEncodingException si falla la generación del token
     */
    @Operation(
            summary = "Inicia sesión",
            description = """
                    Permite obtener un token de acceso con el correo electrónico y la contraseña.
                    El bloqueo temporal por intentos fallidos se aplica a la combinación
                    de correo electrónico y dirección IP del cliente.
                    """
    )
    @SecurityRequirements
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Devuelve el token de acceso, su tipo y su validez en segundos."
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "El cuerpo de la solicitud contiene datos inválidos."
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "Credenciales no válidas."
                    ),
                    @ApiResponse(
                            responseCode = "429",
                            description = "El inicio de sesión está bloqueado temporalmente para la combinación de correo electrónico y dirección IP.",
                            headers = @Header(
                                    name = "Retry-After",
                                    description = "Segundos restantes hasta poder reintentar el inicio de sesión.",
                                    schema = @Schema(type = "integer", format = "int64", example = "900")
                            )
                    )
            }
    )
    @PostMapping("/login")
    public ResponseEntity<ApiSuccessResponse<AuthResponse>> login(
            @Valid
            @RequestBody LoginRequest request,

            HttpServletRequest httpServletRequest
    ) {
        String clientIp = resolveClientIp(httpServletRequest);

        loginProtectionService.blockedUntil(request.email(), clientIp)
                .ifPresent(blockedUntil -> {
                    throw new LoginTemporarilyBlockedException(blockedUntil);
                });

        try {
            AuthResponse authResponse = authService.login(request);

            loginProtectionService.registerSuccess(request.email(), clientIp);

            return ResponseEntity.ok(
                    ApiSuccessResponse.success(
                            authResponse,
                            "Inicio de sesión correcto."
                    )
            );
        } catch (AuthenticationException exception) {
            loginProtectionService.registerFailure(request.email(), clientIp);
            throw exception;
        }
    }

    /**
     * Obtiene la dirección IP del cliente.
     *
     * <p>Usa {@code CF-Connecting-IP} si la cabecera contiene texto. En caso
     * contrario, usa la dirección remota de la conexión.</p>
     *
     * <p>En Render se verificó el valor que entrega Cloudflare comparándolo con la dirección IP
     * pública del cliente mediante un registro temporal que se retiró tras la comprobación.</p>
     *
     * @param request petición HTTP entrante
     * @return dirección IP del cliente
     */
    private String resolveClientIp(HttpServletRequest request) {
        String cloudflareClientIp = request.getHeader("CF-Connecting-IP");

        if (cloudflareClientIp != null && !cloudflareClientIp.isBlank()) {
            return cloudflareClientIp;
        }

        String remoteAddress = request.getRemoteAddr();
        return remoteAddress;
    }
}
