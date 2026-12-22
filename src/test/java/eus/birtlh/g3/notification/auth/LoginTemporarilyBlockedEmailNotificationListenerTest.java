package eus.birtlh.g3.notification.auth;

import eus.birtlh.g3.auth.event.LoginTemporarilyBlockedEvent;
import eus.birtlh.g3.notification.email.EmailNotification;
import eus.birtlh.g3.notification.email.EmailNotificationService;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;

import java.time.Instant;
import java.util.List;

import static eus.birtlh.g3.notification.NotificationFixtures.usuario;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginTemporarilyBlockedEmailNotificationListenerTest {

    private static final String PRIMER_ADMIN = "admin1@example.com";
    private static final String SEGUNDO_ADMIN = "admin2@example.com";
    private static final LoginTemporarilyBlockedEvent BLOQUEO = new LoginTemporarilyBlockedEvent(
            "ane@example.com", "192.0.2.10", Instant.parse("2026-01-15T10:00:00Z"),
            Instant.parse("2026-01-15T10:15:00Z")
    );

    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailNotificationService emailNotificationService;
    @InjectMocks
    private LoginTemporarilyBlockedEmailNotificationListener listener;

    @Test
    @DisplayName("Cada administrador habilitado recibe el correo con la IP y las fechas del bloqueo")
    void notificarBloqueo_enviaUnCorreoACadaAdministradorHabilitado() {
        prepararAdministradores();

        listener.handle(BLOQUEO);

        verify(userRepository).findAllByRoleAndEnabledTrue(Role.ROLE_ADMINISTRATOR);
        List<EmailNotification> correosCapturados = correos();
        assertThat(correosCapturados).extracting(EmailNotification::recipient)
                .containsExactly(PRIMER_ADMIN, SEGUNDO_ADMIN);
        assertThat(correosCapturados).allSatisfy(correo -> {
            assertThat(correo.subject()).isEqualTo("Alerta de seguridad: bloqueo temporal de inicio de sesión");
            assertThat(correo.body()).contains(
                    BLOQUEO.email(), BLOQUEO.ipAddress(), "15/01/2026 a las 11:00:00", "15/01/2026 a las 11:15:00"
            );
        });
    }

    @Test
    @DisplayName("La alerta se omite si no hay administradores habilitados")
    void notificarBloqueo_sinAdministradoresHabilitadosOmiteElEnvio() {
        when(userRepository.findAllByRoleAndEnabledTrue(Role.ROLE_ADMINISTRATOR)).thenReturn(List.of());

        listener.handle(BLOQUEO);

        verifyNoInteractions(emailNotificationService);
    }

    @Test
    @DisplayName("El fallo del primer correo permite avisar al siguiente administrador")
    void notificarBloqueo_siFallaUnCorreoContinuaConElSiguienteAdministrador() {
        prepararAdministradores();
        doThrow(new MailSendException("Fallo SMTP de prueba")).doNothing()
                .when(emailNotificationService).sendEmail(any(EmailNotification.class));

        listener.handle(BLOQUEO);

        assertThat(correos()).extracting(EmailNotification::recipient)
                .containsExactly(PRIMER_ADMIN, SEGUNDO_ADMIN);
    }

    private void prepararAdministradores() {
        List<User> administradores = List.of(
                usuario("Ane", "García", PRIMER_ADMIN),
                usuario("Mikel", "Lasa", SEGUNDO_ADMIN)
        );
        when(userRepository.findAllByRoleAndEnabledTrue(Role.ROLE_ADMINISTRATOR)).thenReturn(administradores);
    }

    private List<EmailNotification> correos() {
        ArgumentCaptor<EmailNotification> captor = ArgumentCaptor.forClass(EmailNotification.class);
        verify(emailNotificationService, times(2)).sendEmail(captor.capture());
        return captor.getAllValues();
    }
}
