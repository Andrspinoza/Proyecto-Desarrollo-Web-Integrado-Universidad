package com.utp.quesale.subscriptions.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class PaymentRequiredException extends BusinessRuleViolationException {
    public PaymentRequiredException() {
        super("Paid plans are activated with a payment");
    }
}
