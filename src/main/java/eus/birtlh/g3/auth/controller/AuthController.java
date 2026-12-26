package eus.birtlh.g3.auth.controller;

import eus.birtlh.g3.auth.dto.AuthResponse;
import eus.birtlh.g3.auth.dto.LoginRequest;
import eus.birtlh.g3.auth.exception.LoginTemporarilyBlockedException;
import eus.birtlh.g3.auth.service.AuthService;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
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

    /**
     * Inicia sesión con correo electrónico y contraseña.
     *
     * <p>El servicio comprueba si hay un bloqueo vigente para la combinación de correo electrónico y dirección IP.</p>
     *
     * @param loginRequest       correo electrónico y contraseña del usuario
     * @param httpServletRequest petición HTTP de la que se obtiene la dirección IP del cliente
     * @return respuesta HTTP 200 con el token de acceso, su tipo y su validez en segundos
     * @throws LoginTemporarilyBlockedException                             si la combinación de correo electrónico y
     *                                                                      dirección IP está bloqueada
     * @throws AuthenticationException                                      si las credenciales no son válidas o la
     *                                                                      cuenta está deshabilitada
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
                            description = """
                                    La autenticación se ha rechazado por credenciales no válidas o porque la
                                    cuenta está deshabilitada.
                                    """
                    ),
                    @ApiResponse(
                            responseCode = "429",
                            description = """
                                    El inicio de sesión está bloqueado temporalmente para la combinación de
                                    correo electrónico y dirección IP.
                                    """,
                            headers = @Header(
                                    name = "Retry-After",
                                    description = "Segundos restantes hasta poder reintentar el inicio de sesión.",
                                    schema = @Schema(
                                            type = "integer",
                                            format = "int64",
                                            example = "900"
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "No se ha podido generar el token de acceso."
                    )
            }
    )
    @PostMapping("/login")
    public ResponseEntity<ApiSuccessResponse<AuthResponse>> login(
            @Valid
            @RequestBody
            LoginRequest loginRequest,

            HttpServletRequest httpServletRequest
    ) {
        String clientIp = resolveClientIp(httpServletRequest);
        AuthResponse response = authService.login(loginRequest, clientIp);

        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        response,
                        "Inicio de sesión correcto."
                )
        );
    }

    /**
     * Obtiene la dirección IP del cliente.
     *
     * <p>Usa {@code CF-Connecting-IP} si la cabecera contiene texto. En caso
     * contrario, usa la dirección remota de la conexión.</p>
     *
     * <p>Para usar {@code CF-Connecting-IP} en el bloqueo de inicio de sesión, el despliegue
     * debe garantizar que un proxy de confianza controla el valor de esa cabecera.</p>
     *
     * @param httpServletRequest petición HTTP entrante
     * @return dirección IP del cliente
     */
    private String resolveClientIp(@NonNull HttpServletRequest httpServletRequest) {
        // TODO: Verificar que el proxy de confianza controla CF-Connecting-IP en cada despliegue que la use.
        String cloudflareClientIp = httpServletRequest.getHeader("CF-Connecting-IP");

        if (cloudflareClientIp != null && !cloudflareClientIp.isBlank()) {
            return cloudflareClientIp;
        }

        return httpServletRequest.getRemoteAddr();
    }
}
