package com.utp.quesale.confessions.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class UnsafeConfessionException extends BusinessRuleViolationException {
    public UnsafeConfessionException(String reason) {
        super(reason);
    }
}
