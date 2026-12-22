package eus.birtlh.g3.notification.incident;

import eus.birtlh.g3.incident.Incident;
import eus.birtlh.g3.incident.event.IncidentResponsibleInspectorReassignedEvent;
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
class IncidentResponsibleInspectorReassignedNotificationListenerTest {

    private static final long INCIDENCIA = 1L;
    private static final long INSPECTOR = 2L;
    private static final long ADMINISTRADOR = 3L;
    private static final String CORREO_INSPECTOR = "leire@example.com";
    private static final IncidentResponsibleInspectorReassignedEvent TRASPASO =
            new IncidentResponsibleInspectorReassignedEvent(INCIDENCIA, INSPECTOR, ADMINISTRADOR);

    @Mock
    private IncidentRepository incidentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailNotificationService emailNotificationService;
    @Mock
    private TelegramNotificationService telegramNotificationService;
    @InjectMocks
    private IncidentResponsibleInspectorReassignedNotificationListener listener;

    @Test
    @DisplayName("El nuevo inspector recibe el aviso de traspaso con los datos de la incidencia")
    void notificarTraspaso_enviaLosAvisosConLosDatosDelNuevoResponsable() {
        prepararIncidenciaEInspector();
        User administrador = usuario("Mikel", "Lasa", "mikel@example.com");
        when(userRepository.findById(ADMINISTRADOR)).thenReturn(Optional.of(administrador));

        listener.handle(TRASPASO);

        String asunto = "Cambio de inspector responsable de la incidencia " + CODIGO_INCIDENCIA;
        EmailNotification correo = correoEnviado();
        assertThat(correo.recipient()).isEqualTo(CORREO_INSPECTOR);
        assertThat(correo.subject()).isEqualTo(asunto);
        assertThat(correo.body()).contains(
                CODIGO_INCIDENCIA, CODIGO_PREVENTIVO, "BOM-001 · Bomba hidráulica", DESCRIPCION,
                "Gravedad: Alta", "Traspasado por: Mikel Lasa"
        );
        assertThat(mensajeTelegram()).contains(
                asunto, CODIGO_PREVENTIVO, "BOM-001 · Bomba hidráulica", DESCRIPCION, "Gravedad: Alta",
                "Nuevo inspector responsable: " + CORREO_INSPECTOR, "Traspasado por: Mikel Lasa"
        );
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("Se omiten los avisos si falta la incidencia o el nuevo inspector")
    void notificarTraspaso_siFaltaLaIncidenciaOElInspectorOmiteLosEnvios(boolean faltaIncidencia) {
        Optional<Incident> incidenciaDisponible = faltaIncidencia ? Optional.empty() : Optional.of(incidencia());
        Optional<User> inspectorDisponible =
                faltaIncidencia ? Optional.of(usuario("Leire", "García", CORREO_INSPECTOR)) : Optional.empty();
        when(incidentRepository.findForAssignmentNotificationById(INCIDENCIA)).thenReturn(incidenciaDisponible);
        when(userRepository.findById(INSPECTOR)).thenReturn(inspectorDisponible);

        listener.handle(TRASPASO);

        verifyNoInteractions(emailNotificationService, telegramNotificationService);
    }

    @Test
    @DisplayName("Si falta el administrador que hizo el traspaso, ambos avisos indican que el dato no está disponible")
    void notificarTraspaso_siFaltaElAdministradorIndicaNoDisponible() {
        prepararIncidenciaEInspector();
        when(userRepository.findById(ADMINISTRADOR)).thenReturn(Optional.empty());

        listener.handle(TRASPASO);

        assertThat(correoEnviado().body()).contains("Traspasado por: No disponible");
        assertThat(mensajeTelegram()).contains("Traspasado por: No disponible");
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("Un fallo de correo o Telegram permite intentar los dos envíos de traspaso")
    void notificarTraspaso_siFallaUnCanalMantieneElEnvioPorElOtro(boolean fallaCorreo) {
        prepararIncidenciaEInspector();
        if (fallaCorreo) {
            doThrow(new MailSendException("Fallo SMTP de prueba")).when(emailNotificationService).sendEmail(any());
        } else {
            doThrow(new RestClientException("Fallo HTTP de prueba")).when(telegramNotificationService).sendMessage(anyString());
        }

        listener.handle(TRASPASO);

        verify(emailNotificationService).sendEmail(any(EmailNotification.class));
        verify(telegramNotificationService).sendMessage(anyString());
    }

    private void prepararIncidenciaEInspector() {
        Incident incidenciaDisponible = incidencia();
        User inspector = usuario("Leire", "García", CORREO_INSPECTOR);
        when(incidentRepository.findForAssignmentNotificationById(INCIDENCIA)).thenReturn(Optional.of(incidenciaDisponible));
        when(userRepository.findById(INSPECTOR)).thenReturn(Optional.of(inspector));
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
