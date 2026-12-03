package com.utp.quesale.marketplace.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ResourceNotFoundException;

public class ListingPhotoNotFoundException extends ResourceNotFoundException {
    public ListingPhotoNotFoundException() {
        super("Listing photo not found");
    }
}
