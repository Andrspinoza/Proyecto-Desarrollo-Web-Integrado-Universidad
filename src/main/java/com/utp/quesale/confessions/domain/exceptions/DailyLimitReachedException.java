package com.utp.quesale.confessions.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class DailyLimitReachedException extends BusinessRuleViolationException {
    public DailyLimitReachedException(int limit) {
        super("You can publish at most " + limit + " confessions per day");
    }
}
