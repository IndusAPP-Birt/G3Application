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
 * Controlador REST que expone las operaciones públicas de autenticación.
 */
@Tag(
        name = "Autenticación",
        description = "Inicio de sesión y obtención de tokens JWT para consumir la API."
)
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final LoginProtectionService loginProtectionService;

    /**
     * Autentica un usuario mediante email y contraseña y devuelve un token de acceso JWT.
     *
     * <p>Limita temporalmente los intentos fallidos por combinación de correo electrónico e IP
     * cliente. Si la clave está bloqueada, no intenta autenticarla y devuelve HTTP 429.</p>
     *
     * @param request credenciales normalizadas y validadas del usuario
     * @param httpServletRequest petición HTTP desde la que se resuelve la IP cliente
     * @return respuesta HTTP 200 con el token de acceso, su tipo y su duración
     */
    @Operation(
            summary = "Inicia sesión",
            description = "Autentica un usuario mediante email y contraseña y devuelve un token de acceso JWT. Limita temporalmente los intentos fallidos por correo electrónico e IP cliente."
    )
    @SecurityRequirements
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Inicio de sesión correcto."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Las credenciales no tienen un formato válido."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Las credenciales no son válidas o el usuario está deshabilitado."
            ),
            @ApiResponse(
                    responseCode = "429",
                    description = "Se ha superado el límite temporal de intentos de inicio de sesión.",
                    headers = @Header(
                            name = "Retry-After",
                            description = "Segundos restantes hasta poder reintentar el inicio de sesión.",
                            schema = @Schema(type = "integer", format = "int64", example = "900")
                    )
            )
    })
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
     * Obtiene la IP del cliente priorizando la cabecera proporcionada por Cloudflare.
     *
     * <p>En producción usa {@code CF-Connecting-IP}; en entornos sin proxy, como el
     * desarrollo local, usa la dirección remota de la conexión.</p>
     *
     * <p>La cabecera {@code CF-Connecting-IP} se utiliza únicamente en el despliegue
     * tras Cloudflare, donde representa la dirección pública del cliente. Su uso fue
     * verificado en Render comparando temporalmente el valor recibido con la IP pública
     * del cliente. No se conserva dicho registro para evitar almacenar IPs en los logs
     * de producción.</p>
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
