package com.utp.quesale.games.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class GameFinishedException extends BusinessRuleViolationException {
    public GameFinishedException() {
        super("The game is already over");
    }
}
