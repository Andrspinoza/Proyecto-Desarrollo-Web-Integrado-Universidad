package com.utp.quesale.academics.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class DuplicateAcademicException extends BusinessRuleViolationException {
    public DuplicateAcademicException(String message) {
        super(message);
    }
}
