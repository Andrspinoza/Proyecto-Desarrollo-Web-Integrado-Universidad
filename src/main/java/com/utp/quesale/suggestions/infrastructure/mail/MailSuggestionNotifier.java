package com.utp.quesale.suggestions.infrastructure.mail;

import com.utp.quesale.suggestions.domain.aggregates.Suggestion;
import com.utp.quesale.suggestions.domain.services.SuggestionNotifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class MailSuggestionNotifier implements SuggestionNotifier {
    private static final Logger log = LoggerFactory.getLogger(MailSuggestionNotifier.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String from;
    private final String inbox;

    public MailSuggestionNotifier(ObjectProvider<JavaMailSender> mailSender,
                                  @Value("${app.mail.from:no-reply@quesale.local}") String from,
                                  @Value("${app.suggestions.inbox:contacto@que-sale.me}") String inbox) {
        this.mailSender = mailSender;
        this.from = from;
        this.inbox = inbox;
    }

    @Override
    public void notifyTeam(Suggestion suggestion) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.info("Sugerencia {} recibida (SMTP no configurado)", suggestion.getId());
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(inbox);
        message.setSubject("Nueva sugerencia #" + suggestion.getId());
        message.setText("Estudiante: " + (suggestion.getAuthorId() == null ? "sin sesión" : "#" + suggestion.getAuthorId())
                + "\nFecha: " + suggestion.getCreatedAt() + "\n\n" + suggestion.getText());
        sender.send(message);
    }
}
