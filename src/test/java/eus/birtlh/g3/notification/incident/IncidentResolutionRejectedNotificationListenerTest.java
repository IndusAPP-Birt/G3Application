package eus.birtlh.g3.notification.incident;

import eus.birtlh.g3.incident.event.IncidentResolutionRejectedEvent;
import eus.birtlh.g3.notification.email.EmailNotification;
import eus.birtlh.g3.notification.email.EmailNotificationService;
import eus.birtlh.g3.notification.telegram.TelegramNotificationService;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

import static eus.birtlh.g3.notification.NotificationFixtures.CODIGO_INCIDENCIA;
import static eus.birtlh.g3.notification.NotificationFixtures.usuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IncidentResolutionRejectedNotificationListenerTest {

    private static final long TECNICO = 2L;
    private static final String CORREO_TECNICO = "iker@example.com";
    private static final IncidentResolutionRejectedEvent RECHAZO = new IncidentResolutionRejectedEvent(
            CODIGO_INCIDENCIA, "REJ0000001", TECNICO, "La pérdida de presión continúa."
    );

    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailNotificationService emailNotificationService;
    @Mock
    private TelegramNotificationService telegramNotificationService;
    @InjectMocks
    private IncidentResolutionRejectedNotificationListener listener;

    @Test
    @DisplayName("El técnico recibe en ambos avisos el código REJ y el motivo del rechazo")
    void notificarRechazo_enviaCorreoYTelegramConElCodigoREJYElMotivo() {
        prepararTecnico();

        listener.handle(RECHAZO);

        ArgumentCaptor<EmailNotification> correo = ArgumentCaptor.forClass(EmailNotification.class);
        ArgumentCaptor<String> mensaje = ArgumentCaptor.forClass(String.class);
        verify(emailNotificationService).sendEmail(correo.capture());
        verify(telegramNotificationService).sendMessage(mensaje.capture());
        String asunto = "Resolución rechazada · Incidencia " + CODIGO_INCIDENCIA;
        assertThat(correo.getValue().recipient()).isEqualTo(CORREO_TECNICO);
        assertThat(correo.getValue().subject()).isEqualTo(asunto);
        assertThat(correo.getValue().body()).contains(CODIGO_INCIDENCIA, RECHAZO.rejectionActionCode(), RECHAZO.reason());
        assertThat(mensaje.getValue()).contains(
                asunto, RECHAZO.rejectionActionCode(), RECHAZO.reason(), "Técnico asignado: Iker Lasa"
        );
    }

    @Test
    @DisplayName("Se omiten los avisos de rechazo si falta el técnico")
    void notificarRechazo_siFaltaElTecnicoOmiteLosEnvios() {
        when(userRepository.findById(TECNICO)).thenReturn(Optional.empty());

        listener.handle(RECHAZO);

        verifyNoInteractions(emailNotificationService, telegramNotificationService);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("Un fallo de correo o Telegram permite intentar los dos envíos de rechazo")
    void notificarRechazo_siFallaUnCanalMantieneElEnvioPorElOtro(boolean fallaCorreo) {
        prepararTecnico();
        if (fallaCorreo) {
            doThrow(new MailSendException("Fallo SMTP de prueba")).when(emailNotificationService).sendEmail(any());
        } else {
            doThrow(new RestClientException("Fallo HTTP de prueba")).when(telegramNotificationService).sendMessage(anyString());
        }

        listener.handle(RECHAZO);

        verify(emailNotificationService).sendEmail(any(EmailNotification.class));
        verify(telegramNotificationService).sendMessage(anyString());
    }

    private void prepararTecnico() {
        User tecnico = usuario("Iker", "Lasa", CORREO_TECNICO);
        when(userRepository.findById(TECNICO)).thenReturn(Optional.of(tecnico));
    }
}
