package com.utp.quesale.iam.infrastructure.mail;

import com.utp.quesale.iam.domain.exceptions.VerificationEmailDeliveryException;
import com.utp.quesale.iam.domain.services.VerificationEmailSender;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class MailVerificationEmailSender implements VerificationEmailSender {

    private static final Logger log = LoggerFactory.getLogger(MailVerificationEmailSender.class);
    private static final String SUBJECT = "Tu código de ¿Qué sale?";

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String from;

    public MailVerificationEmailSender(ObjectProvider<JavaMailSender> mailSender,
                                       @Value("${app.mail.from:no-reply@quesale.local}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    @Override
    public void send(String toEmail, String recipientName, String verificationCode) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.info("Código de verificación para {} (SMTP no configurado): {}", toEmail, verificationCode);
            return;
        }
        try {
            sender.send(EmailLayout.buildCode(sender, from, toEmail, SUBJECT, recipientName,
                    "Escribe este código en ¿Qué sale? para terminar de crear tu cuenta. Vence en 15 minutos.",
                    verificationCode,
                    "Si no creaste una cuenta en ¿Qué sale?, ignora este mensaje."));
        } catch (MailException | MessagingException ex) {
            log.warn("Falló el envío del correo de verificación a {}: {}", toEmail, ex.getMessage());
            throw new VerificationEmailDeliveryException();
        }
    }
}
