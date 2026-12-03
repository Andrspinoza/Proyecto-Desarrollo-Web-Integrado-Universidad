package com.utp.quesale.connections.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class RequestQuotaExceededException extends BusinessRuleViolationException {
    public RequestQuotaExceededException(String message) {
        super(message);
    }
}
