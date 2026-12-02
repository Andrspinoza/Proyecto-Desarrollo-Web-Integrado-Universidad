package com.utp.quesale.marketplace.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class ProhibitedListingException extends BusinessRuleViolationException {
    public ProhibitedListingException() {
        super("This listing is not allowed in the marketplace");
    }
}
