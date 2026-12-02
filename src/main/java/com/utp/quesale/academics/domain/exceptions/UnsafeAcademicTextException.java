package com.utp.quesale.academics.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class UnsafeAcademicTextException extends BusinessRuleViolationException {
    public UnsafeAcademicTextException(String message) {
        super(message);
    }
}
