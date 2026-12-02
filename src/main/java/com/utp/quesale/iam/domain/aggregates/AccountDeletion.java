package com.utp.quesale.iam.domain.aggregates;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import com.utp.quesale.iam.domain.exceptions.AccountDeletionNotPendingException;
import com.utp.quesale.iam.domain.exceptions.InvalidDeletionConfirmationException;
import com.utp.quesale.iam.domain.exceptions.TooManyVerificationAttemptsException;
import com.utp.quesale.iam.domain.exceptions.VerificationTokenExpiredException;
import com.utp.quesale.shared.domain.model.aggregates.AbstractDomainAggregateRoot;

import java.time.Duration;
import java.time.Instant;

public class AccountDeletion extends AbstractDomainAggregateRoot<AccountDeletion> {

    public static final String CONFIRMATION_WORD = "ELIMINAR";
    public static final int MAX_ATTEMPTS = 5;

    public enum Status { PENDING, CANCELLED, COMPLETED }

    private final Long id;
    private final Long studentId;
    private final Instant requestedAt;
    private Instant scheduledFor;
    private Status status;
    private String codeHash;
    private Instant codeExpiresAt;
    private int failedAttempts;
    private Instant closedAt;

    public static AccountDeletion request(Long studentId, Duration grace, Instant now) {
        if (grace == null || grace.isNegative()) throw new IllegalArgumentException("Grace period cannot be negative");
        if (now == null) throw new IllegalArgumentException("Current time is required");
        return new AccountDeletion(null, studentId, now, now.plus(grace), Status.PENDING, null, null, 0, null);
    }

    public AccountDeletion(Long id, Long studentId, Instant requestedAt, Instant scheduledFor, Status status,
                           String codeHash, Instant codeExpiresAt, int failedAttempts, Instant closedAt) {
        if (studentId == null || studentId <= 0) throw new IllegalArgumentException("Student id must be positive");
        if (requestedAt == null) throw new IllegalArgumentException("Requested at is required");
        if (scheduledFor == null || scheduledFor.isBefore(requestedAt))
            throw new IllegalArgumentException("Scheduled date must not be before the request");
        if (status == null) throw new IllegalArgumentException("Status is required");
        if (failedAttempts < 0) throw new IllegalArgumentException("Failed attempts cannot be negative");
        this.id = id;
        this.studentId = studentId;
        this.requestedAt = requestedAt;
        this.scheduledFor = scheduledFor;
        this.status = status;
        this.codeHash = codeHash;
        this.codeExpiresAt = codeExpiresAt;
        this.failedAttempts = failedAttempts;
        this.closedAt = closedAt;
    }

    public void cancel(Instant now) {
        requirePending();
        status = Status.CANCELLED;
        closedAt = now;
    }

    public void issueImmediateCode(String hash, Duration ttl, Instant now) {
        requirePending();
        if (hash == null || hash.isBlank()) throw new IllegalArgumentException("Code hash is required");
        codeHash = hash;
        codeExpiresAt = now.plus(ttl);
        failedAttempts = 0;
    }

    public void confirmImmediately(String hash, String word, Instant now) {
        requirePending();
        if (codeHash == null) throw new InvalidDeletionConfirmationException("Request a confirmation code first");
        if (failedAttempts >= MAX_ATTEMPTS) throw new TooManyVerificationAttemptsException();
        if (!now.isBefore(codeExpiresAt)) throw new VerificationTokenExpiredException();
        if (!codeHash.equals(hash) || !CONFIRMATION_WORD.equals(word == null ? null : word.strip())) {
            failedAttempts++;
            throw new InvalidDeletionConfirmationException(
                    "Code or confirmation word is incorrect; %d attempts left".formatted(MAX_ATTEMPTS - failedAttempts));
        }
        scheduledFor = now;
        codeHash = null;
        codeExpiresAt = null;
    }

    public boolean isDue(Instant now) {
        return status == Status.PENDING && !now.isBefore(scheduledFor);
    }

    public void complete(Instant now) {
        if (!isDue(now)) throw new AccountDeletionNotPendingException(studentId);
        status = Status.COMPLETED;
        closedAt = now;
        registerDomainEvent(new StudentAccountDeletedEvent(studentId, now));
    }

    public boolean isPending() {
        return status == Status.PENDING;
    }

    private void requirePending() {
        if (status != Status.PENDING) throw new AccountDeletionNotPendingException(studentId);
    }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public Instant getRequestedAt() { return requestedAt; }
    public Instant getScheduledFor() { return scheduledFor; }
    public Status getStatus() { return status; }
    public String getCodeHash() { return codeHash; }
    public Instant getCodeExpiresAt() { return codeExpiresAt; }
    public int getFailedAttempts() { return failedAttempts; }
    public Instant getClosedAt() { return closedAt; }
}
