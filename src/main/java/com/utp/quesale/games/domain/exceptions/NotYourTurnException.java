package com.utp.quesale.games.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class NotYourTurnException extends BusinessRuleViolationException {
    public NotYourTurnException() {
        super("It is not your turn");
    }
}
