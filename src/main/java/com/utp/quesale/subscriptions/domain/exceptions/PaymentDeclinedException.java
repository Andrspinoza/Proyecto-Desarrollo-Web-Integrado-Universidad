package com.utp.quesale.subscriptions.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class PaymentDeclinedException extends BusinessRuleViolationException {
    public PaymentDeclinedException(String userMessage) {
        super(userMessage == null || userMessage.isBlank() ? "The payment was declined" : userMessage);
    }
}
