package eus.birtlh.g3.notification.email;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Envía notificaciones de correo electrónico en texto plano mediante SMTP.
 *
 * <p>El remitente se obtiene de {@code spring.mail.username}.</p>
 */
@Service
@RequiredArgsConstructor
public class SmtpEmailNotificationService implements EmailNotificationService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String sender;

    /**
     * Envía un correo en texto plano mediante la conexión SMTP configurada.
     *
     * @param emailNotification mensaje con destinatario, asunto y contenido
     * @throws org.springframework.mail.MailException si falla el envío del correo
     */
    @Override
    public void sendEmail(@NonNull EmailNotification emailNotification) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(emailNotification.recipient());
        message.setSubject(emailNotification.subject());
        message.setText(emailNotification.body());

        mailSender.send(message);
    }
}
