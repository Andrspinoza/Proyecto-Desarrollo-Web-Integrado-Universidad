package com.utp.quesale.confessions.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ResourceNotFoundException;

public class ConfessionNotFoundException extends ResourceNotFoundException {
    public ConfessionNotFoundException(Long id) {
        super("Confession not found: " + id);
    }
}
