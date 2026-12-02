package com.utp.quesale.confessions.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ForbiddenOperationException;

public class ConfessionNotYoursException extends ForbiddenOperationException {
    public ConfessionNotYoursException() {
        super("Only the author can do this");
    }
}
