package com.utp.quesale.marketplace.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ResourceNotFoundException;

public class ListingNotFoundException extends ResourceNotFoundException {
    public ListingNotFoundException(Long listingId) {
        super("Listing not found: " + listingId);
    }
}
