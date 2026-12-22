package eus.birtlh.g3.notification.incident;

import eus.birtlh.g3.incident.Incident;
import eus.birtlh.g3.incident.event.IncidentAssignedEvent;
import eus.birtlh.g3.incident.repository.IncidentRepository;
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
import static eus.birtlh.g3.notification.NotificationFixtures.CODIGO_PREVENTIVO;
import static eus.birtlh.g3.notification.NotificationFixtures.DESCRIPCION;
import static eus.birtlh.g3.notification.NotificationFixtures.incidencia;
import static eus.birtlh.g3.notification.NotificationFixtures.usuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IncidentAssignedNotificationListenerTest {

    private static final long INCIDENCIA = 1L;
    private static final long TECNICO = 2L;
    private static final long INSPECTOR = 3L;
    private static final String CORREO_TECNICO = "iker@example.com";

    @Mock
    private IncidentRepository incidentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailNotificationService emailNotificationService;
    @Mock
    private TelegramNotificationService telegramNotificationService;
    @InjectMocks
    private IncidentAssignedNotificationListener listener;

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("El técnico recibe el aviso de asignación o reasignación por correo y Telegram")
    void notificarAsignacion_enviaCorreoYTelegramConLosDatosDeLaIncidencia(boolean reasignacion) {
        prepararIncidenciaYTecnico();
        User inspector = usuario("Ane", "García", "ane@example.com");
        when(userRepository.findById(INSPECTOR)).thenReturn(Optional.of(inspector));

        listener.handle(evento(reasignacion));

        String asunto = "Incidencia %s %s".formatted(CODIGO_INCIDENCIA, reasignacion ? "reasignada" : "asignada");
        String autor = (reasignacion ? "Reasignado por" : "Asignado por") + ": Ane García";
        EmailNotification correo = correoEnviado();
        assertThat(correo.recipient()).isEqualTo(CORREO_TECNICO);
        assertThat(correo.subject()).isEqualTo(asunto);
        assertThat(correo.body()).contains(
                CODIGO_INCIDENCIA, CODIGO_PREVENTIVO, "BOM-001 · Bomba hidráulica", DESCRIPCION, "Gravedad: Alta", autor
        );
        assertThat(mensajeTelegram()).contains(
                asunto, CODIGO_PREVENTIVO, "BOM-001 · Bomba hidráulica", DESCRIPCION, "Gravedad: Alta",
                "Técnico asignado: " + CORREO_TECNICO, autor
        );
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("Se omiten los avisos si falta la incidencia o el técnico")
    void notificarAsignacion_siFaltaLaIncidenciaOElTecnicoOmiteLosEnvios(boolean faltaIncidencia) {
        Optional<Incident> incidenciaDisponible = faltaIncidencia ? Optional.empty() : Optional.of(incidencia());
        Optional<User> tecnicoDisponible =
                faltaIncidencia ? Optional.of(usuario("Iker", "Lasa", CORREO_TECNICO)) : Optional.empty();
        when(incidentRepository.findForAssignmentNotificationById(INCIDENCIA)).thenReturn(incidenciaDisponible);
        when(userRepository.findById(TECNICO)).thenReturn(tecnicoDisponible);

        listener.handle(evento(false));

        verifyNoInteractions(emailNotificationService, telegramNotificationService);
    }

    @Test
    @DisplayName("Si falta el inspector que asignó, ambos avisos indican que el dato no está disponible")
    void notificarAsignacion_siFaltaElInspectorIndicaNoDisponible() {
        prepararIncidenciaYTecnico();
        when(userRepository.findById(INSPECTOR)).thenReturn(Optional.empty());

        listener.handle(evento(false));

        assertThat(correoEnviado().body()).contains("Asignado por: No disponible");
        assertThat(mensajeTelegram()).contains("Asignado por: No disponible");
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("Un fallo de correo o Telegram permite intentar los dos envíos de asignación")
    void notificarAsignacion_siFallaUnCanalMantieneElEnvioPorElOtro(boolean fallaCorreo) {
        prepararIncidenciaYTecnico();
        if (fallaCorreo) {
            doThrow(new MailSendException("Fallo SMTP de prueba")).when(emailNotificationService).sendEmail(any());
        } else {
            doThrow(new RestClientException("Fallo HTTP de prueba")).when(telegramNotificationService).sendMessage(anyString());
        }

        listener.handle(evento(false));

        verify(emailNotificationService).sendEmail(any(EmailNotification.class));
        verify(telegramNotificationService).sendMessage(anyString());
    }

    private void prepararIncidenciaYTecnico() {
        Incident incidenciaDisponible = incidencia();
        User tecnico = usuario("Iker", "Lasa", CORREO_TECNICO);
        when(incidentRepository.findForAssignmentNotificationById(INCIDENCIA)).thenReturn(Optional.of(incidenciaDisponible));
        when(userRepository.findById(TECNICO)).thenReturn(Optional.of(tecnico));
    }

    private IncidentAssignedEvent evento(boolean reasignacion) {
        return new IncidentAssignedEvent(INCIDENCIA, TECNICO, INSPECTOR, reasignacion);
    }

    private EmailNotification correoEnviado() {
        ArgumentCaptor<EmailNotification> captor = ArgumentCaptor.forClass(EmailNotification.class);
        verify(emailNotificationService).sendEmail(captor.capture());
        return captor.getValue();
    }

    private String mensajeTelegram() {
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(telegramNotificationService).sendMessage(captor.capture());
        return captor.getValue();
    }
}
