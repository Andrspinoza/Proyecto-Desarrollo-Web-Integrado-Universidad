package com.utp.quesale.iam.application.handlers.commands;

import com.utp.quesale.iam.application.assemblers.IamDtoAssembler;
import com.utp.quesale.iam.application.commands.ConfirmEmailVerificationCommand;
import com.utp.quesale.iam.application.commands.IssueEmailVerificationCommand;
import com.utp.quesale.iam.application.commands.ResendEmailVerificationCommand;
import com.utp.quesale.iam.application.dtos.EmailVerificationStatusDto;
import com.utp.quesale.iam.domain.aggregates.EmailVerification;
import com.utp.quesale.iam.domain.exceptions.EmailAlreadyVerifiedException;
import com.utp.quesale.iam.domain.exceptions.EmailVerificationNotFoundException;
import com.utp.quesale.iam.domain.exceptions.InvalidVerificationCodeException;
import com.utp.quesale.iam.domain.exceptions.ResendTooSoonException;
import com.utp.quesale.iam.domain.repositories.EmailVerificationRepository;
import com.utp.quesale.iam.domain.services.VerificationEmailSender;
import com.utp.quesale.iam.domain.valueobjects.VerificationCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class EmailVerificationCommandHandler {

    private final EmailVerificationRepository repository;
    private final VerificationEmailSender sender;
    private final Clock clock;
    private final Duration ttl;
    private final Duration resendCooldown;

    public EmailVerificationCommandHandler(EmailVerificationRepository repository,
                                           VerificationEmailSender sender,
                                           Clock clock,
                                           @Value("${app.verification.ttl-minutes:15}") long ttlMinutes,
                                           @Value("${app.verification.resend-cooldown-seconds:60}") long cooldownSeconds) {
        this.repository = repository;
        this.sender = sender;
        this.clock = clock;
        this.ttl = Duration.ofMinutes(ttlMinutes);
        this.resendCooldown = Duration.ofSeconds(cooldownSeconds);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handle(IssueEmailVerificationCommand command) {
        issue(command.studentId(), command.email(), command.recipientName());
    }

    @Transactional(noRollbackFor = InvalidVerificationCodeException.class)
    public EmailVerificationStatusDto handle(ConfirmEmailVerificationCommand command) {
        String codeHash = VerificationCode.hashOf(command.email(), command.code());
        EmailVerification verification = repository.findLatestByEmail(command.email())
                .orElseThrow(() -> new InvalidVerificationCodeException(0));
        try {
            verification.confirm(codeHash, clock.instant());
        } catch (InvalidVerificationCodeException ex) {
            repository.save(verification);
            throw ex;
        }
        return IamDtoAssembler.toStatusDto(repository.save(verification));
    }

    @Transactional
    public void handle(ResendEmailVerificationCommand command) {
        Long studentId = command.studentId();
        if (repository.findVerifiedByStudentId(studentId).isPresent())
            throw new EmailAlreadyVerifiedException(studentId);
        EmailVerification last = repository.findLatestByStudentId(studentId)
                .orElseThrow(() -> new EmailVerificationNotFoundException(studentId));
        Instant now = clock.instant();
        Duration elapsed = Duration.between(last.getCreatedAt(), now);
        if (elapsed.compareTo(resendCooldown) < 0)
            throw new ResendTooSoonException(resendCooldown.minus(elapsed).toSeconds() + 1);
        issue(studentId, last.getEmail(), localPart(last.getEmail()));
    }

    private void issue(Long studentId, String email, String recipientName) {
        VerificationCode code = VerificationCode.generate(email);
        while (repository.findByTokenHash(code.hash()).isPresent()) code = VerificationCode.generate(email);
        EmailVerification verification = EmailVerification.issue(studentId, email, code.hash(), ttl, clock.instant());
        repository.save(verification);
        sender.send(verification.getEmail(), recipientName, code.raw());
    }

    private static String localPart(String email) {
        return email.substring(0, email.indexOf('@'));
    }
}
