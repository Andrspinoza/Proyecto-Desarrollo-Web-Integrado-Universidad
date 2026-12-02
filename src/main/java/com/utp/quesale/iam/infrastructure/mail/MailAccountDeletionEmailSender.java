package com.utp.quesale.iam.infrastructure.mail;

import com.utp.quesale.iam.domain.services.AccountDeletionEmailSender;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
public class MailAccountDeletionEmailSender implements AccountDeletionEmailSender {

    private static final Logger log = LoggerFactory.getLogger(MailAccountDeletionEmailSender.class);
    private static final DateTimeFormatter DATE = DateTimeFormatter
            .ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-PE")).withZone(ZoneId.of("America/Lima"));

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String from;
    private final String appUrl;

    public MailAccountDeletionEmailSender(ObjectProvider<JavaMailSender> mailSender,
                                          @Value("${app.mail.from:no-reply@quesale.local}") String from,
                                          @Value("${app.verification.base-url:http://localhost:8080}") String appUrl) {
        this.mailSender = mailSender;
        this.from = from;
        this.appUrl = appUrl;
    }

    @Override
    public void sendScheduled(String toEmail, Instant scheduledFor) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.info("Eliminación de la cuenta {} programada para {} (SMTP no configurado)", toEmail, scheduledFor);
            return;
        }
        try {
            sender.send(EmailLayout.build(sender, from, toEmail, "Tu cuenta de ¿Qué sale? se eliminará", localPart(toEmail),
                    "Recibimos tu solicitud para eliminar tu cuenta. Tu perfil ya no es visible y todo se borrará el "
                            + DATE.format(scheduledFor) + ". Si cambias de opinión, entra antes de esa fecha y cancela la eliminación.",
                    "Abrir ¿Qué sale?", appUrl,
                    "Si no lo pediste tú, entra ahora, cancela la eliminación y cambia tu contraseña."));
        } catch (MailException | MessagingException ex) {
            throw new IllegalStateException("Account deletion email could not be delivered", ex);
        }
    }

    @Override
    public void sendCode(String toEmail, String code) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.info("Código para eliminar ahora la cuenta {} (SMTP no configurado): {}", toEmail, code);
            return;
        }
        try {
            sender.send(EmailLayout.buildCode(sender, from, toEmail, "Código para eliminar tu cuenta de ¿Qué sale?", localPart(toEmail),
                    "Escribe este código junto con la palabra ELIMINAR para borrar tu cuenta de inmediato. Vence en 15 minutos y no se puede deshacer.",
                    code,
                    "Si no lo pediste tú, no compartas este código y cambia tu contraseña."));
        } catch (MailException | MessagingException ex) {
            log.warn("Falló el envío del código de eliminación a {}: {}", toEmail, ex.getMessage());
            throw new IllegalStateException("Account deletion code could not be delivered", ex);
        }
    }

    private static String localPart(String email) {
        int at = email.indexOf('@');
        return at > 0 ? email.substring(0, at) : email;
    }
}
