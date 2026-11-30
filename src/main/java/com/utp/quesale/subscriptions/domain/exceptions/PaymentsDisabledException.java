package com.utp.quesale.subscriptions.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class PaymentsDisabledException extends BusinessRuleViolationException {
    public PaymentsDisabledException() {
        super("Payments are not configured");
    }
}
