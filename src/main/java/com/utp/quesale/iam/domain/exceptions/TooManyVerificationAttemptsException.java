package com.utp.quesale.iam.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class TooManyVerificationAttemptsException extends BusinessRuleViolationException {
    public TooManyVerificationAttemptsException() {
        super("Too many incorrect attempts; request a new code");
    }
}
