package eus.birtlh.g3.auth.service;

import eus.birtlh.g3.auth.config.JwtConfiguration;
import eus.birtlh.g3.auth.config.JwtProperties;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtServiceTest {

    private static final String CORREO = "ane@example.com";
    private static final String EMISOR = "https://auth.example.test";
    private static final Duration VALIDEZ = Duration.ofSeconds(95);
    private static final JwtProperties PROPIEDADES =
            new JwtProperties(Base64.getEncoder().encodeToString(new byte[32]), EMISOR, VALIDEZ);

    @Test
    @DisplayName("El token emitido incluye correo, rol y emisor")
    void emitirToken_usaElCorreoComoSujetoEIncluyeElRolYElEmisorConfigurado() {
        Jwt token = emitirYValidar();

        assertThat(token.getSubject()).isEqualTo(CORREO);
        assertThat(token.getClaimAsString("role")).isEqualTo("ROLE_INSPECTOR");
        assertThat(token.getClaimAsString("iss")).isEqualTo(EMISOR);
    }

    @Test
    @DisplayName("La diferencia entre emisión y caducidad coincide con la duración configurada")
    void emitirToken_estableceLaCaducidadSegunLaDuracionConfigurada() {
        Jwt token = emitirYValidar();

        assertThat(token.getIssuedAt()).isNotNull();
        assertThat(token.getExpiresAt()).isNotNull();
        assertThat(Duration.between(token.getIssuedAt(), token.getExpiresAt())).isEqualTo(VALIDEZ);
    }

    private Jwt emitirYValidar() {
        UserPrincipal principal = mock(UserPrincipal.class);
        when(principal.getUsername()).thenReturn(CORREO);
        when(principal.getRole()).thenReturn(Role.ROLE_INSPECTOR);
        JwtConfiguration configuracion = new JwtConfiguration();
        SecretKey clave = configuracion.jwtSigningKey(PROPIEDADES);
        JwtService servicio = new JwtService(configuracion.jwtEncoder(clave), PROPIEDADES);

        String token = servicio.generateAccessToken(principal);

        return configuracion.jwtDecoder(clave, PROPIEDADES).decode(token);
    }
}
