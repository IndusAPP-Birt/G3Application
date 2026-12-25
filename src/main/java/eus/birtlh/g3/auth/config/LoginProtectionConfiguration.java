package eus.birtlh.g3.auth.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import eus.birtlh.g3.auth.protection.LoginAttempt;
import eus.birtlh.g3.auth.protection.LoginAttemptKey;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Configura la caché local utilizada para limitar los intentos de inicio de sesión.
 *
 * <p>Cada instancia mantiene sus propios recuentos y bloqueos en memoria.
 * Al reiniciarla, ese estado se pierde.</p>
 */
@Configuration
@EnableConfigurationProperties(LoginProtectionProperties.class)
public class LoginProtectionConfiguration {

    /**
     * Crea la caché local de intentos fallidos. Desde la última escritura, cada entrada caduca
     * al transcurrir el mayor de los dos plazos configurados, la ventana de recuento y la
     * duración del bloqueo.
     *
     * @param properties configuración de los plazos y del tamaño máximo de la caché
     * @return caché local de intentos fallidos por combinación de correo electrónico y dirección IP
     */
    @Bean
    public Cache<LoginAttemptKey, LoginAttempt> loginAttemptsCache(
            @NonNull LoginProtectionProperties properties
    ) {
        // TODO: Usar variables locales failureWindow y blockDuration para simplificar la comparación.
        Duration cacheEntryTtl = properties.failureWindow().compareTo(
                properties.blockDuration()
        ) >= 0
                ? properties.failureWindow()
                : properties.blockDuration();

        return Caffeine.newBuilder()
                .maximumSize(properties.cacheMaximumSize())
                .expireAfterWrite(cacheEntryTtl)
                .build();
    }
}
