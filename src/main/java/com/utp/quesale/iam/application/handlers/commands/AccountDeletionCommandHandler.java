package com.utp.quesale.iam.application.handlers.commands;

import com.utp.quesale.iam.application.commands.CancelAccountDeletionCommand;
import com.utp.quesale.iam.application.commands.CompleteAccountDeletionCommand;
import com.utp.quesale.iam.application.commands.ConfirmImmediateDeletionCommand;
import com.utp.quesale.iam.application.commands.IssueImmediateDeletionCodeCommand;
import com.utp.quesale.iam.application.commands.RequestAccountDeletionCommand;
import com.utp.quesale.iam.application.dtos.AccountDeletionStatusDto;
import com.utp.quesale.iam.domain.aggregates.AccountDeletion;
import com.utp.quesale.iam.domain.exceptions.AccountDeletionAlreadyRequestedException;
import com.utp.quesale.iam.domain.exceptions.AccountDeletionNotPendingException;
import com.utp.quesale.iam.domain.exceptions.IncorrectPasswordException;
import com.utp.quesale.iam.domain.exceptions.InvalidDeletionConfirmationException;
import com.utp.quesale.iam.domain.repositories.AccountDeletionRepository;
import com.utp.quesale.iam.domain.services.AccountCredentials;
import com.utp.quesale.iam.domain.services.AccountDeletionEmailSender;
import com.utp.quesale.iam.domain.valueobjects.VerificationCode;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;

@Service
public class AccountDeletionCommandHandler {

    private static final Logger log = LoggerFactory.getLogger(AccountDeletionCommandHandler.class);
    private static final Duration CODE_TTL = Duration.ofMinutes(15);

    private final AccountDeletionRepository repository;
    private final AccountCredentials credentials;
    private final AccountDeletionEmailSender sender;
    private final FeatureFlags features;
    private final ApplicationEventPublisher publisher;
    private final Clock clock;
    private final Duration grace;

    public AccountDeletionCommandHandler(AccountDeletionRepository repository, AccountCredentials credentials,
                                         AccountDeletionEmailSender sender, FeatureFlags features,
                                         ApplicationEventPublisher publisher, Clock clock,
                                         @Value("${app.account-deletion.grace-days:30}") long graceDays) {
        this.repository = repository;
        this.credentials = credentials;
        this.sender = sender;
        this.features = features;
        this.publisher = publisher;
        this.clock = clock;
        this.grace = Duration.ofDays(graceDays);
    }

    @Transactional
    public AccountDeletionStatusDto handle(RequestAccountDeletionCommand command) {
        features.require(Feature.ACCOUNT_DELETION);
        Long studentId = command.studentId();
        if (!credentials.passwordMatches(studentId, command.password())) throw new IncorrectPasswordException();
        if (repository.findPendingByStudentId(studentId).isPresent())
            throw new AccountDeletionAlreadyRequestedException(studentId);
        AccountDeletion saved = repository.save(AccountDeletion.request(studentId, grace, clock.instant()));
        credentials.emailOf(studentId).ifPresent(email -> {
            try {
                sender.sendScheduled(email, saved.getScheduledFor());
            } catch (RuntimeException ex) {
                log.warn("No se pudo avisar por correo la eliminación programada del estudiante {}: {}", studentId, ex.getMessage());
            }
        });
        return new AccountDeletionStatusDto(true, saved.getScheduledFor());
    }

    @Transactional
    public void handle(CancelAccountDeletionCommand command) {
        AccountDeletion deletion = pending(command.studentId());
        deletion.cancel(clock.instant());
        repository.save(deletion);
    }

    @Transactional
    public void handle(IssueImmediateDeletionCodeCommand command) {
        features.require(Feature.ACCOUNT_DELETION);
        AccountDeletion deletion = pending(command.studentId());
        String email = credentials.emailOf(command.studentId())
                .orElseThrow(() -> new AccountDeletionNotPendingException(command.studentId()));
        VerificationCode code = VerificationCode.generate(email);
        deletion.issueImmediateCode(code.hash(), CODE_TTL, clock.instant());
        repository.save(deletion);
        sender.sendCode(email, code.raw());
    }

    @Transactional(noRollbackFor = InvalidDeletionConfirmationException.class)
    public void handle(ConfirmImmediateDeletionCommand command) {
        features.require(Feature.ACCOUNT_DELETION);
        AccountDeletion deletion = pending(command.studentId());
        String email = credentials.emailOf(command.studentId())
                .orElseThrow(() -> new AccountDeletionNotPendingException(command.studentId()));
        try {
            deletion.confirmImmediately(VerificationCode.hashOf(email, command.code()),
                    command.confirmationWord(), clock.instant());
        } catch (InvalidDeletionConfirmationException ex) {
            repository.save(deletion);
            throw ex;
        }
        complete(deletion);
    }

    @Transactional
    public void handle(CompleteAccountDeletionCommand command) {
        repository.findPendingByStudentId(command.studentId())
                .filter(deletion -> deletion.isDue(clock.instant()))
                .ifPresent(this::complete);
    }

    private void complete(AccountDeletion deletion) {
        deletion.complete(clock.instant());
        repository.save(deletion);
        deletion.pullDomainEvents().forEach(publisher::publishEvent);
    }

    private AccountDeletion pending(Long studentId) {
        return repository.findPendingByStudentId(studentId)
                .orElseThrow(() -> new AccountDeletionNotPendingException(studentId));
    }
}
