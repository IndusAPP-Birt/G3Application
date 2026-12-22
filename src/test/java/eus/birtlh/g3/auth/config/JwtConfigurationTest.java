package eus.birtlh.g3.auth.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.oauth2.jwt.JwsHeader;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtConfigurationTest {

    private static final String EMISOR = "https://auth.example.test";
    private static final String SUJETO = "ane@example.com";
    private static final Duration VALIDEZ = Duration.ofMinutes(15);

    private final JwtConfiguration configuracion = new JwtConfiguration();

    @ParameterizedTest(name = "{0} bytes")
    @ValueSource(ints = {32, 48})
    @DisplayName("La configuración admite claves de prueba Base64 de 32 bytes o más")
    void configurarFirma_aceptaUnaClaveBase64DeAlMenosTreintaYDosBytes(int longitud) {
        byte[] bytes = new byte[longitud];
        JwtProperties propiedades = new JwtProperties(Base64.getEncoder().encodeToString(bytes), EMISOR, VALIDEZ);

        SecretKey clave = configuracion.jwtSigningKey(propiedades);

        assertThat(clave.getEncoded()).containsExactly(bytes);
        assertThat(clave.getAlgorithm()).isEqualTo("HmacSHA256");
    }

    @Test
    @DisplayName("La configuración rechaza claves que no están en Base64 o no llegan a 32 bytes")
    void configurarFirma_rechazaUnaClaveNoValidaEnBase64ODemasiadoCorta() {
        JwtProperties noBase64 = new JwtProperties("###", EMISOR, VALIDEZ);
        JwtProperties corta = propiedadesConClaveDe(31);

        assertThatThrownBy(() -> configuracion.jwtSigningKey(noBase64)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> configuracion.jwtSigningKey(corta))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 bytes");
    }

    @Test
    @DisplayName("El decodificador acepta un token vigente emitido para el emisor configurado")
    void validarToken_aceptaUnTokenVigenteEmitidoConLaConfiguracionDePruebas() {
        JwtProperties propiedades = propiedadesConClaveDe(32);
        SecretKey clave = configuracion.jwtSigningKey(propiedades);
        Instant ahora = Instant.now();
        String token = emitir(clave, EMISOR, ahora.minusSeconds(5), ahora.plus(VALIDEZ));

        Jwt validado = configuracion.jwtDecoder(clave, propiedades).decode(token);

        assertThat(validado.getSubject()).isEqualTo(SUJETO);
        assertThat(validado.getClaimAsString("iss")).isEqualTo(EMISOR);
    }

    @Test
    @DisplayName("El decodificador rechaza un token caducado o emitido por otro emisor")
    void validarToken_rechazaUnTokenCaducadoODeOtroEmisor() {
        JwtProperties propiedades = propiedadesConClaveDe(32);
        SecretKey clave = configuracion.jwtSigningKey(propiedades);
        JwtDecoder validador = configuracion.jwtDecoder(clave, propiedades);
        Instant ahora = Instant.now();
        String caducado = emitir(clave, EMISOR, ahora.minus(Duration.ofHours(1)), ahora.minus(Duration.ofMinutes(10)));
        String deOtroEmisor = emitir(clave, "https://otro.example.test", ahora.minusSeconds(5), ahora.plus(VALIDEZ));

        assertThatThrownBy(() -> validador.decode(caducado)).isInstanceOf(JwtValidationException.class);
        assertThatThrownBy(() -> validador.decode(deOtroEmisor)).isInstanceOf(JwtValidationException.class);
    }

    private String emitir(SecretKey clave, String emisor, Instant emision, Instant expiracion) {
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(emisor).subject(SUJETO)
                .issuedAt(emision).expiresAt(expiracion).build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        return configuracion.jwtEncoder(clave).encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
    }

    private static JwtProperties propiedadesConClaveDe(int longitud) {
        return new JwtProperties(Base64.getEncoder().encodeToString(new byte[longitud]), EMISOR, VALIDEZ);
    }
}
