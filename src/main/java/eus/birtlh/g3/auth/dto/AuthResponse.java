package eus.birtlh.g3.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Datos devueltos tras una autenticación correcta.
 *
 * @param accessToken token JWT de acceso
 * @param tokenType tipo de token utilizado en la cabecera de autorización, normalmente
 * {@code Bearer}
 * @param expiresIn duración del token en segundos
 */
@Schema(
        description = "Datos devueltos tras una autenticación correcta."
)
public record AuthResponse(
        @Schema(
                description = "Token JWT que debe enviarse en las peticiones autenticadas.",
                example = "eyJhbGciOiJSUzI1NiJ9..."
        )
        String accessToken,

        @Schema(
                description = "Tipo de token que acompaña al valor de acceso.",
                example = "Bearer"
        )
        String tokenType,

        @Schema(
                description = "Duración de validez del token, expresada en segundos.",
                example = "3600",
                format = "int64"
        )
        long expiresIn
) {
}
