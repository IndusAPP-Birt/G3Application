package eus.birtlh.g3.auth.config;

import com.github.benmanes.caffeine.cache.Cache;
import eus.birtlh.g3.auth.protection.LoginAttempt;
import eus.birtlh.g3.auth.protection.LoginAttemptKey;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class LoginProtectionConfigurationTest {

    private final LoginProtectionConfiguration configuracion = new LoginProtectionConfiguration();

    @ParameterizedTest(name = "ventana {0} min, bloqueo {1} min")
    @CsvSource({"10, 5, 10", "5, 10, 10", "5, 5, 5"})
    @DisplayName("La caché caduca tras el mayor plazo entre la ventana y el bloqueo")
    void configurarCache_aplicaElMayorPlazoEntreLaVentanaDeRecuentoYElBloqueo(
            long ventana, long bloqueo, long plazoEsperado
    ) {
        LoginProtectionProperties propiedades = new LoginProtectionProperties(
                3, Duration.ofMinutes(ventana), Duration.ofMinutes(bloqueo), 20
        );
        Cache<LoginAttemptKey, LoginAttempt> cache = configuracion.loginAttemptsCache(propiedades);

        assertThat(cache.policy().expireAfterWrite().orElseThrow().getExpiresAfter())
                .isEqualTo(Duration.ofMinutes(plazoEsperado));
    }

    @Test
    @DisplayName("La caché aplica el máximo de combinaciones configurado")
    void configurarCache_aplicaElTamanoMaximoConfigurado() {
        LoginProtectionProperties propiedades = new LoginProtectionProperties(3, Duration.ofMinutes(5), Duration.ofMinutes(5), 7);
        Cache<LoginAttemptKey, LoginAttempt> cache = configuracion.loginAttemptsCache(propiedades);

        assertThat(cache.policy().eviction().orElseThrow().getMaximum()).isEqualTo(7);
    }
}
