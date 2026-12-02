package com.utp.quesale.academics.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ForbiddenOperationException;

public class AcademicNotAllowedException extends ForbiddenOperationException {
    public AcademicNotAllowedException(String message) {
        super(message);
    }
}
