package com.utp.quesale.profiles.application.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class GalleryFullException extends BusinessRuleViolationException {
    public GalleryFullException(int max) {
        super("You can have at most %d extra photos".formatted(max));
    }
}
