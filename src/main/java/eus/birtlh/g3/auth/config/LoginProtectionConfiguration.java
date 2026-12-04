package eus.birtlh.g3.auth.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import eus.birtlh.g3.auth.protection.LoginAttempt;
import eus.birtlh.g3.auth.protection.LoginAttemptKey;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Configura la caché local utilizada para limitar los intentos de inicio de sesión.
 */
@Configuration
@EnableConfigurationProperties(LoginProtectionProperties.class)
public class LoginProtectionConfiguration {

    /**
     * Crea la caché de intentos fallidos, limitada en tamaño y con una expiración que cubre tanto
     * la ventana de fallos como el periodo de bloqueo.
     *
     * @param properties valores configurados para la protección de inicio de sesión
     * @return caché local de intentos de inicio de sesión por correo e IP
     */
    @Bean
    public Cache<LoginAttemptKey, LoginAttempt> loginAttemptsCache(
            LoginProtectionProperties properties
    ) {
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
