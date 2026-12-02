package com.utp.quesale.confessions.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class AlreadyReportedException extends BusinessRuleViolationException {
    public AlreadyReportedException() {
        super("You already reported this");
    }
}
