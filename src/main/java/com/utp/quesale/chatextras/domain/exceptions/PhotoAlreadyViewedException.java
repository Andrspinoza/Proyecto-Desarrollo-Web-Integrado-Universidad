package com.utp.quesale.chatextras.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class PhotoAlreadyViewedException extends BusinessRuleViolationException {
    public PhotoAlreadyViewedException() {
        super("This photo can only be seen once and it was already seen");
    }
}
