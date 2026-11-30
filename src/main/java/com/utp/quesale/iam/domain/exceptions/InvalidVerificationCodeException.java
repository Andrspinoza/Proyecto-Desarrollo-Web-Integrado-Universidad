package com.utp.quesale.iam.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class InvalidVerificationCodeException extends BusinessRuleViolationException {
    public InvalidVerificationCodeException(int attemptsLeft) {
        super("Verification code is incorrect; %d attempts left".formatted(attemptsLeft));
    }
}
