package com.utp.quesale.complaints.infrastructure.mail;

import com.utp.quesale.complaints.domain.aggregates.Complaint;
import com.utp.quesale.complaints.domain.services.ComplaintNotifier;
import com.utp.quesale.complaints.domain.valueobjects.ComplaintKind;
import com.utp.quesale.complaints.domain.valueobjects.ContractedItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
public class MailComplaintNotifier implements ComplaintNotifier {
    private static final Logger log = LoggerFactory.getLogger(MailComplaintNotifier.class);
    private static final DateTimeFormatter DATE = DateTimeFormatter
            .ofPattern("d 'de' MMMM 'de' yyyy, HH:mm", Locale.forLanguageTag("es-PE")).withZone(ZoneId.of("America/Lima"));

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String from;
    private final String inbox;
    private final String provider;

    public MailComplaintNotifier(ObjectProvider<JavaMailSender> mailSender,
                                 @Value("${app.mail.from:no-reply@quesale.local}") String from,
                                 @Value("${app.complaints.inbox:contacto@que-sale.me}") String inbox,
                                 @Value("${app.complaints.provider:¿Qué sale? · André Espinoza}") String provider) {
        this.mailSender = mailSender;
        this.from = from;
        this.inbox = inbox;
        this.provider = provider;
    }

    @Override
    public void sendCopies(Complaint complaint) {
        JavaMailSender sender = mailSender.getIfAvailable();
        String body = sheet(complaint);
        if (sender == null) {
            log.info("Hoja de reclamación {} registrada (SMTP no configurado)", complaint.code());
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(complaint.getEmail());
        message.setBcc(inbox);
        message.setReplyTo(inbox);
        message.setSubject("Libro de Reclamaciones · " + complaint.code());
        message.setText(body);
        sender.send(message);
    }

    String sheet(Complaint c) {
        String kind = c.getKind() == ComplaintKind.CLAIM ? "Reclamo" : "Queja";
        String item = c.getItem() == ContractedItem.PRODUCT ? "Producto" : "Servicio";
        String amount = c.getAmountCents() == null ? "No indicado" : "S/ %.2f".formatted(c.getAmountCents() / 100.0);
        return """
                Hoja de reclamación virtual %s
                Fecha: %s
                Proveedor: %s

                1. Consumidor
                Nombre: %s
                Documento: %s %s
                Domicilio: %s
                Teléfono: %s
                Correo: %s
                Padre, madre o apoderado: %s

                2. Bien contratado
                Tipo: %s
                Monto: %s
                Descripción: %s

                3. Detalle
                Tipo: %s
                Detalle: %s
                Pedido: %s

                Responderemos a este correo en un plazo máximo de %d días hábiles.
                Reclamo: disconformidad con el producto o servicio. Queja: malestar con la atención, sin relación con el producto o servicio.
                """.formatted(c.code(), DATE.format(c.getCreatedAt()), provider, c.getFullName(), c.getDocumentType(),
                c.getDocumentNumber(), c.getAddress(), c.getPhone(), c.getEmail(),
                c.getGuardianName() == null ? "No aplica" : c.getGuardianName(), item, amount, c.getItemDescription(), kind,
                c.getDetail(), c.getRequest(), Complaint.RESPONSE_BUSINESS_DAYS);
    }
}
