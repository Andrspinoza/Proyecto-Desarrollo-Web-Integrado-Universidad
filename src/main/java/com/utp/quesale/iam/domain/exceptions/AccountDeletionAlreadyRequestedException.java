package com.utp.quesale.iam.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class AccountDeletionAlreadyRequestedException extends BusinessRuleViolationException {
    public AccountDeletionAlreadyRequestedException(Long studentId) {
        super("Student %d already requested the deletion of the account".formatted(studentId));
    }
}
