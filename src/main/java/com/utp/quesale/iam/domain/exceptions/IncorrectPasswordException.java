package com.utp.quesale.iam.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ForbiddenOperationException;

public class IncorrectPasswordException extends ForbiddenOperationException {
    public IncorrectPasswordException() {
        super("Password is incorrect");
    }
}
