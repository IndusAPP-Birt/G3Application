package eus.birtlh.g3.auth.controller;

import eus.birtlh.g3.auth.dto.AuthResponse;
import eus.birtlh.g3.auth.dto.LoginRequest;
import eus.birtlh.g3.auth.service.AuthService;
import eus.birtlh.g3.common.dto.ApiSuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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

    /**
     * Autentica un usuario mediante email y contraseña y devuelve un token de acceso JWT.
     *
     * @param request credenciales normalizadas y validadas del usuario
     * @return respuesta HTTP 200 con el token de acceso, su tipo y su duración
     */
    @Operation(
            summary = "Inicia sesión",
            description = "Autentica un usuario mediante email y contraseña y devuelve un token de acceso JWT."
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
            )
    })
    @PostMapping("/login")
    public ResponseEntity<ApiSuccessResponse<AuthResponse>> login(
            @Valid
            @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(
                ApiSuccessResponse.success(
                        authService.login(request),
                        "Inicio de sesión correcto."
                )
        );
    }
}
