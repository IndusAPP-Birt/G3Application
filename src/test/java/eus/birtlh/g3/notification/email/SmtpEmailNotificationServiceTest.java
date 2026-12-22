package eus.birtlh.g3.notification.email;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SmtpEmailNotificationServiceTest {

    private static final String REMITENTE = "avisos@example.com";
    private static final EmailNotification AVISO =
            new EmailNotification("ane@example.com", "Aviso de mantenimiento", "Revisión de la bomba.");

    @Mock
    private JavaMailSender mailSender;

    private SmtpEmailNotificationService servicio;

    @BeforeEach
    void prepararServicio() {
        servicio = new SmtpEmailNotificationService(mailSender);
        ReflectionTestUtils.setField(servicio, "sender", REMITENTE);
    }

    @Test
    @DisplayName("El correo conserva el remitente, el destinatario, el asunto y el cuerpo")
    void enviarCorreo_usaElRemitenteConfiguradoYConservaDestinatarioAsuntoYCuerpo() {
        servicio.sendEmail(AVISO);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        SimpleMailMessage correo = captor.getValue();
        assertThat(correo.getFrom()).isEqualTo(REMITENTE);
        assertThat(correo.getTo()).containsExactly(AVISO.recipient());
        assertThat(correo.getSubject()).isEqualTo(AVISO.subject());
        assertThat(correo.getText()).isEqualTo(AVISO.body());
    }

    @Test
    @DisplayName("El servicio propaga el fallo de envío SMTP")
    void enviarCorreo_propagaElErrorDelServidorDeCorreo() {
        MailSendException error = new MailSendException("Fallo SMTP de prueba");
        doThrow(error).when(mailSender).send(any(SimpleMailMessage.class));

        assertThatThrownBy(() -> servicio.sendEmail(AVISO)).isSameAs(error);
    }
}
