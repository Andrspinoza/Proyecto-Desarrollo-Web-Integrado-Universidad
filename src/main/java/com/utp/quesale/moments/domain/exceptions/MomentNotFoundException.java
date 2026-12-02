package com.utp.quesale.moments.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ResourceNotFoundException;

public class MomentNotFoundException extends ResourceNotFoundException {
    public MomentNotFoundException(Long momentId) {
        super("Moment not found: " + momentId);
    }
}
