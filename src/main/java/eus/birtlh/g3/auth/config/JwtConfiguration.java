package eus.birtlh.g3.auth.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * Configura la firma y la validación de tokens JWT con HS256.
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtConfiguration {

    /**
     * Longitud mínima, en bytes, de una clave simétrica para HS256.
     */
    private static final int HS256_MINIMUM_KEY_LENGTH_BYTES = 32;

    /**
     * Decodifica la clave Base64 y comprueba que tenga al menos 32 bytes (256 bits).
     *
     * @param properties configuración que contiene la clave de firma codificada en Base64
     * @return clave simétrica para firmar y validar tokens JWT con HS256
     * @throws IllegalArgumentException si la clave configurada no está codificada en Base64 válido
     * @throws IllegalStateException    si la clave decodificada tiene menos de 32 bytes
     */
    @Bean
    public SecretKey jwtSigningKey(@NonNull JwtProperties properties) {
        byte[] keyBytes = Base64.getDecoder().decode(properties.signingKey());

        if (keyBytes.length < HS256_MINIMUM_KEY_LENGTH_BYTES) {
            throw new IllegalStateException(
                    "La clave JWT_SIGNING_KEY debe tener al menos 32 bytes (256 bits) una vez decodificada."
            );
        }

        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    /**
     * Crea el codificador que firma los JWT con la clave simétrica suministrada.
     * El algoritmo HS256 se selecciona al construir la cabecera en
     * {@link eus.birtlh.g3.auth.service.JwtService}.
     *
     * @param jwtSigningKey clave simétrica de firma
     * @return codificador JWT
     */
    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSigningKey) {
        return new NimbusJwtEncoder(
                new ImmutableSecret<>(jwtSigningKey)
        );
    }

    /**
     * Crea el decodificador que valida la firma, la caducidad y el emisor de los JWT recibidos.
     *
     * @param jwtSigningKey clave simétrica de validación
     * @param properties    configuración que contiene el emisor esperado
     * @return decodificador JWT configurado para HS256
     */
    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey jwtSigningKey,
            @NonNull JwtProperties properties
    ) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSigningKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(properties.issuer())
        );

        return decoder;
    }
}
