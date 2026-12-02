package com.utp.quesale.confessions.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ResourceNotFoundException;

public class ReplyNotFoundException extends ResourceNotFoundException {
    public ReplyNotFoundException(Long id) {
        super("Reply not found: " + id);
    }
}
