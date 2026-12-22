package eus.birtlh.g3.notification.preventive;

import eus.birtlh.g3.notification.email.EmailNotification;
import eus.birtlh.g3.notification.email.EmailNotificationService;
import eus.birtlh.g3.notification.telegram.TelegramNotificationService;
import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.preventive.event.PreventiveAssignedEvent;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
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

import static eus.birtlh.g3.notification.NotificationFixtures.CODIGO_PREVENTIVO;
import static eus.birtlh.g3.notification.NotificationFixtures.PLAN;
import static eus.birtlh.g3.notification.NotificationFixtures.preventivo;
import static eus.birtlh.g3.notification.NotificationFixtures.usuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreventiveAssignedNotificationListenerTest {

    private static final long PREVENTIVO = 1L;
    private static final long INSPECTOR = 2L;
    private static final String CORREO_INSPECTOR = "ane@example.com";

    @Mock
    private PreventiveRepository preventiveRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailNotificationService emailNotificationService;
    @Mock
    private TelegramNotificationService telegramNotificationService;
    @InjectMocks
    private PreventiveAssignedNotificationListener listener;

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("El inspector recibe el aviso de asignación o reasignación del preventivo por ambos canales")
    void notificarAsignacion_enviaCorreoYTelegramConLosDatosDelPreventivo(boolean reasignacion) {
        prepararPreventivoEInspector(usuario("Mikel", "Lasa", "mikel@example.com"));

        listener.handle(evento(reasignacion));

        String asunto = "Preventivo %s %s".formatted(CODIGO_PREVENTIVO, reasignacion ? "reasignado" : "asignado");
        String autor = (reasignacion ? "Reasignado por" : "Asignado por") + ": Mikel Lasa";
        EmailNotification correo = correoEnviado();
        assertThat(correo.recipient()).isEqualTo(CORREO_INSPECTOR);
        assertThat(correo.subject()).isEqualTo(asunto);
        assertThat(correo.body()).contains(
                CODIGO_PREVENTIVO, PLAN, "BOM-001 · Bomba hidráulica", "Fecha de vencimiento: 15/01/2026", autor
        );
        assertThat(mensajeTelegram()).contains(
                asunto, PLAN, "BOM-001 · Bomba hidráulica", "Fecha de vencimiento: 15/01/2026",
                "Inspector asignado: " + CORREO_INSPECTOR, autor
        );
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("Se omiten los avisos si falta el preventivo o el inspector")
    void notificarAsignacion_siFaltaElPreventivoOElInspectorOmiteLosEnvios(boolean faltaPreventivo) {
        Optional<Preventive> preventivoDisponible = faltaPreventivo ? Optional.empty() : Optional.of(preventivo(null));
        Optional<User> inspectorDisponible =
                faltaPreventivo ? Optional.of(usuario("Ane", "García", CORREO_INSPECTOR)) : Optional.empty();
        when(preventiveRepository.findForAssignmentNotificationById(PREVENTIVO)).thenReturn(preventivoDisponible);
        when(userRepository.findById(INSPECTOR)).thenReturn(inspectorDisponible);

        listener.handle(evento(false));

        verifyNoInteractions(emailNotificationService, telegramNotificationService);
    }

    @Test
    @DisplayName("Si falta el administrador que asignó, ambos avisos indican que está sin registrar")
    void notificarAsignacion_siFaltaElAdministradorIndicaSinRegistrar() {
        prepararPreventivoEInspector(null);

        listener.handle(evento(false));

        assertThat(correoEnviado().body()).contains("Asignado por: Sin registrar");
        assertThat(mensajeTelegram()).contains("Asignado por: Sin registrar");
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("Un fallo de correo o Telegram permite intentar los dos envíos del preventivo")
    void notificarAsignacion_siFallaUnCanalMantieneElEnvioPorElOtro(boolean fallaCorreo) {
        prepararPreventivoEInspector(null);
        if (fallaCorreo) {
            doThrow(new MailSendException("Fallo SMTP de prueba")).when(emailNotificationService).sendEmail(any());
        } else {
            doThrow(new RestClientException("Fallo HTTP de prueba")).when(telegramNotificationService).sendMessage(anyString());
        }

        listener.handle(evento(false));

        verify(emailNotificationService).sendEmail(any(EmailNotification.class));
        verify(telegramNotificationService).sendMessage(anyString());
    }

    private void prepararPreventivoEInspector(User administrador) {
        Preventive preventivoDisponible = preventivo(administrador);
        User inspector = usuario("Ane", "García", CORREO_INSPECTOR);
        when(preventiveRepository.findForAssignmentNotificationById(PREVENTIVO)).thenReturn(Optional.of(preventivoDisponible));
        when(userRepository.findById(INSPECTOR)).thenReturn(Optional.of(inspector));
    }

    private PreventiveAssignedEvent evento(boolean reasignacion) {
        return new PreventiveAssignedEvent(PREVENTIVO, INSPECTOR, reasignacion);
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
