package eus.birtlh.g3.auth.protection;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import eus.birtlh.g3.auth.config.LoginProtectionProperties;
import eus.birtlh.g3.auth.event.LoginTemporarilyBlockedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class LoginProtectionServiceTest {

    private static final String CORREO = "ane@example.com";
    private static final String OTRO_CORREO = "leire@example.com";
    private static final String IP = "192.0.2.10";
    private static final String OTRA_IP = "192.0.2.11";
    private static final LoginAttemptKey CLAVE = new LoginAttemptKey(CORREO, IP);
    private static final LoginAttemptKey OTRA_CLAVE = new LoginAttemptKey(OTRO_CORREO, IP);
    private static final LoginAttemptKey OTRA_CLAVE_POR_IP = new LoginAttemptKey(CORREO, OTRA_IP);
    private static final Duration VENTANA = Duration.ofMinutes(10);
    private static final Duration BLOQUEO = Duration.ofMinutes(5);
    private static final LoginProtectionProperties PROPIEDADES = new LoginProtectionProperties(3, VENTANA, BLOQUEO, 20);

    @Mock
    private ApplicationEventPublisher eventPublisher;
    private Cache<LoginAttemptKey, LoginAttempt> cache;
    private LoginProtectionService servicio;

    @BeforeEach
    void prepararServicio() {
        cache = Caffeine.newBuilder().build();
        servicio = new LoginProtectionService(cache, PROPIEDADES, eventPublisher);
    }

    @Test
    @DisplayName("Se devuelve vacío cuando no hay un bloqueo vigente")
    void consultarBloqueo_devuelveVacioSinIntentosConIntentosPorDebajoDelLimiteOConBloqueoVencido() {
        Instant ahora = Instant.now();
        assertThat(servicio.blockedUntil(CORREO, IP)).isEmpty();

        cache.put(CLAVE, new LoginAttempt(2, ahora.minusSeconds(30), null));
        assertThat(servicio.blockedUntil(CORREO, IP)).isEmpty();

        cache.put(CLAVE, new LoginAttempt(3, ahora.minusSeconds(400), ahora.minusSeconds(100)));
        assertThat(servicio.blockedUntil(CORREO, IP)).isEmpty();
    }

    @Test
    @DisplayName("El mismo correo e IP acumulan fallos aunque el correo llegue con espacios o mayúsculas")
    void registrarFallo_acumulaLosIntentosDelCorreoNormalizadoYLaIp() {
        servicio.registerFailure("  ANE@EXAMPLE.COM  ", IP);
        LoginAttempt primero = cache.getIfPresent(CLAVE);
        assertThat(primero).isNotNull();

        servicio.registerFailure(CORREO, IP);

        assertThat(cache.getIfPresent(CLAVE)).isEqualTo(new LoginAttempt(2, primero.windowStartedAt(), null));
        assertThat(cache.asMap()).containsOnlyKeys(CLAVE);
        assertThat(servicio.blockedUntil(CORREO, IP)).isEmpty();
        verifyNoInteractions(eventPublisher);
    }

    @Test
    @DisplayName("Los intentos de correos o direcciones IP diferentes se cuentan por separado")
    void registrarFallo_mantieneRecuentosIndependientesPorCorreoEIp() {
        servicio.registerFailure(CORREO, IP);
        servicio.registerFailure(CORREO, IP);
        servicio.registerFailure(OTRO_CORREO, IP);
        servicio.registerFailure(CORREO, OTRA_IP);

        comprobarFallos(CLAVE, 2);
        comprobarFallos(OTRA_CLAVE, 1);
        comprobarFallos(OTRA_CLAVE_POR_IP, 1);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    @DisplayName("El fallo que alcanza el límite bloquea la combinación y publica el evento")
    void registrarFallo_alAlcanzarElLimite_bloqueaYPublicaElEventoConSusDatos() {
        servicio.registerFailure(CORREO, IP);
        servicio.registerFailure(CORREO, IP);
        assertThat(servicio.blockedUntil(CORREO, IP)).isEmpty();
        verifyNoInteractions(eventPublisher);

        servicio.registerFailure("  ANE@EXAMPLE.COM  ", IP);

        ArgumentCaptor<LoginTemporarilyBlockedEvent> captor = ArgumentCaptor.forClass(LoginTemporarilyBlockedEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        LoginTemporarilyBlockedEvent evento = captor.getValue();
        comprobarFallos(CLAVE, 3);
        assertThat(evento.email()).isEqualTo(CORREO);
        assertThat(evento.ipAddress()).isEqualTo(IP);
        assertThat(Duration.between(evento.blockedAt(), evento.blockedUntil())).isEqualTo(BLOQUEO);
        assertThat(servicio.blockedUntil(CORREO, IP)).contains(evento.blockedUntil());
    }

    @ParameterizedTest(name = "Ventana de recuento vencida = {0}")
    @ValueSource(booleans = {false, true})
    @DisplayName("Un fallo conserva el bloqueo vigente aunque haya vencido la ventana de recuento")
    void registrarFallo_duranteUnBloqueoVigente_conservaSuFechaYOmiteOtroEvento(boolean ventanaVencida) {
        Instant ahora = Instant.now();
        Instant inicioVentana = ventanaVencida ? ahora.minus(VENTANA).minusSeconds(1) : ahora.minusSeconds(30);
        LoginAttempt bloqueado = new LoginAttempt(3, inicioVentana, ahora.plusSeconds(90));
        cache.put(CLAVE, bloqueado);

        servicio.registerFailure(CORREO, IP);

        assertThat(cache.getIfPresent(CLAVE)).isEqualTo(bloqueado);
        assertThat(servicio.blockedUntil(CORREO, IP)).contains(bloqueado.blockedUntil());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    @DisplayName("El primer fallo tras vencer la ventana inicia un nuevo recuento")
    void registrarFallo_trasVencerLaVentanaIniciaUnNuevoRecuento() {
        Instant inicioAnterior = Instant.now().minus(VENTANA).minusSeconds(1);
        cache.put(CLAVE, new LoginAttempt(2, inicioAnterior, null));

        servicio.registerFailure(CORREO, IP);

        comprobarNuevoRecuento(inicioAnterior);
    }

    @Test
    @DisplayName("El primer fallo tras vencer el bloqueo inicia un nuevo recuento aunque siga dentro de la ventana original")
    void registrarFallo_trasVencerElBloqueoIniciaUnNuevoRecuento() {
        Instant ahora = Instant.now();
        Instant inicioAnterior = ahora.minus(BLOQUEO).minusSeconds(30);
        cache.put(CLAVE, new LoginAttempt(3, inicioAnterior, ahora.minusSeconds(1)));

        servicio.registerFailure(CORREO, IP);

        comprobarNuevoRecuento(inicioAnterior);
    }

    @Test
    @DisplayName("Un login correcto reinicia solo el recuento de su combinación de correo e IP")
    void registrarExito_eliminaSoloLosIntentosDeLaCombinacionAutenticada() {
        servicio.registerFailure(CORREO, IP);
        servicio.registerFailure(OTRO_CORREO, IP);
        servicio.registerFailure(CORREO, OTRA_IP);

        servicio.registerSuccess(" ANE@EXAMPLE.COM ", IP);

        assertThat(cache.asMap()).containsOnlyKeys(OTRA_CLAVE, OTRA_CLAVE_POR_IP);
        servicio.registerFailure(CORREO, IP);
        comprobarFallos(CLAVE, 1);
        comprobarFallos(OTRA_CLAVE, 1);
        comprobarFallos(OTRA_CLAVE_POR_IP, 1);
        verifyNoInteractions(eventPublisher);
    }

    private void comprobarNuevoRecuento(Instant inicioAnterior) {
        LoginAttempt actual = cache.getIfPresent(CLAVE);
        assertThat(actual).isNotNull();
        assertThat(actual.failedAttempts()).isEqualTo(1);
        assertThat(actual.windowStartedAt()).isAfter(inicioAnterior);
        assertThat(actual.blockedUntil()).isNull();
        verifyNoInteractions(eventPublisher);
    }

    private void comprobarFallos(LoginAttemptKey clave, int fallos) {
        LoginAttempt intento = cache.getIfPresent(clave);
        assertThat(intento).isNotNull();
        assertThat(intento.failedAttempts()).isEqualTo(fallos);
    }
}
