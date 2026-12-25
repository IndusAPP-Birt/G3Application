package eus.birtlh.g3.auth.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Configuración de los tokens JWT bajo el prefijo {@code security.jwt}.
 *
 * @param signingKey     clave de firma codificada en Base64, que decodifica {@link JwtConfiguration}
 * @param issuer         emisor incluido en los tokens y comprobado al validarlos
 * @param accessTokenTtl duración de validez del token de acceso
 */
@Validated
@ConfigurationProperties(
        prefix = "security.jwt"
)
public record JwtProperties(
        @NotBlank(
                message = "La clave de firma JWT es obligatoria."
        )
        String signingKey,

        @NotBlank(
                message = "El emisor JWT es obligatorio."
        )
        String issuer,

        // TODO: Validar al arrancar que la duración sea de al menos 1 segundo con @DurationMin.
        @NotNull(
                message = "La duración de validez del token de acceso es obligatoria."
        )
        Duration accessTokenTtl
) {
}
