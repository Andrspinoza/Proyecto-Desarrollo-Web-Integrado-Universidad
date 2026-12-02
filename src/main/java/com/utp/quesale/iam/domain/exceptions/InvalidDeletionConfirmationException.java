package com.utp.quesale.iam.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class InvalidDeletionConfirmationException extends BusinessRuleViolationException {
    public InvalidDeletionConfirmationException(String message) {
        super(message);
    }
}
