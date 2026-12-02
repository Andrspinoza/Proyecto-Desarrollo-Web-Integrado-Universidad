package com.utp.quesale.marketplace.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class TooManyListingsException extends BusinessRuleViolationException {
    public TooManyListingsException(int limit) {
        super("You can have at most " + limit + " active listings");
    }
}
