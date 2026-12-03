package com.utp.quesale.marketplace.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class TooManyListingPhotosException extends BusinessRuleViolationException {
    public TooManyListingPhotosException(int max) {
        super("A listing can have at most %d photos".formatted(max));
    }
}
