package com.utp.quesale.moments.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class TooManyActiveMomentsException extends BusinessRuleViolationException {
    public TooManyActiveMomentsException(int limit) {
        super("You can have at most " + limit + " active moments");
    }
}
