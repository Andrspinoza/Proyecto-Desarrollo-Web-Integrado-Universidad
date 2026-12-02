package com.utp.quesale.iam.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class AccountDeletionNotPendingException extends BusinessRuleViolationException {
    public AccountDeletionNotPendingException(Long studentId) {
        super("Student %d has no pending account deletion".formatted(studentId));
    }
}
