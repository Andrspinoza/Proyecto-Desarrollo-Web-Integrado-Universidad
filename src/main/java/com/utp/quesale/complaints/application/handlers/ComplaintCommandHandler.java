package com.utp.quesale.complaints.application.handlers;

import com.utp.quesale.complaints.application.commands.FileComplaintCommand;
import com.utp.quesale.complaints.application.dtos.ComplaintDto;
import com.utp.quesale.complaints.domain.aggregates.Complaint;
import com.utp.quesale.complaints.domain.repositories.ComplaintRepository;
import com.utp.quesale.complaints.domain.services.ComplaintNotifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class ComplaintCommandHandler {
    private static final Logger log = LoggerFactory.getLogger(ComplaintCommandHandler.class);

    private final ComplaintRepository complaints;
    private final ComplaintNotifier notifier;
    private final Clock clock;

    public ComplaintCommandHandler(ComplaintRepository complaints, ComplaintNotifier notifier, Clock clock) {
        this.complaints = complaints;
        this.notifier = notifier;
        this.clock = clock;
    }

    @Transactional
    public ComplaintDto handle(FileComplaintCommand c) {
        Complaint saved = complaints.save(Complaint.file(c.fullName(), c.documentType(), c.documentNumber(), c.address(), c.phone(),
                c.email(), c.guardianName(), c.item(), c.amountCents(), c.itemDescription(), c.kind(), c.detail(), c.request(),
                clock.instant()));
        try {
            notifier.sendCopies(saved);
        } catch (RuntimeException ex) {
            log.warn("No se pudo enviar la copia de la hoja {}: {}", saved.code(), ex.getMessage());
        }
        return new ComplaintDto(saved.getId(), saved.code(), saved.getKind(), saved.getCreatedAt(),
                Complaint.RESPONSE_BUSINESS_DAYS, saved.getEmail());
    }
}
