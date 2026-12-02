package com.utp.quesale.marketplace.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ForbiddenOperationException;

public class ListingNotYoursException extends ForbiddenOperationException {
    public ListingNotYoursException(Long listingId) {
        super("Only the seller can do this with listing " + listingId);
    }
}
