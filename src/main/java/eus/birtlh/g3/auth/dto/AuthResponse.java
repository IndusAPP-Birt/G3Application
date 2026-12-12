package eus.birtlh.g3.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Datos del token de acceso devuelto al iniciar sesión.
 *
 * @param accessToken token JWT de acceso
 * @param tokenType   esquema {@code Bearer} de la cabecera {@code Authorization}
 * @param expiresIn   duración de validez del token de acceso en segundos
 */
@Schema(
        description = "Token de acceso y su validez tras iniciar sesión."
)
public record AuthResponse(
        @Schema(
                description = "Token JWT que se envía en la cabecera Authorization de las peticiones autenticadas."
        )
        String accessToken,

        @Schema(
                description = "Esquema de autorización que precede al token en la cabecera Authorization.",
                example = "Bearer"
        )
        String tokenType,

        @Schema(
                description = "Duración de validez del token de acceso en segundos.",
                example = "900",
                format = "int64"
        )
        long expiresIn
) {
}
