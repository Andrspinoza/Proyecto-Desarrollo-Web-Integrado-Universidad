package com.utp.quesale.games.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class ActiveGameAlreadyExistsException extends BusinessRuleViolationException {
    public ActiveGameAlreadyExistsException() {
        super("You already have an active game of this kind with that student");
    }
}
