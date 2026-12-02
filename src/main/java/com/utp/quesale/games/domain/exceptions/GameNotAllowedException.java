package com.utp.quesale.games.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ForbiddenOperationException;

public class GameNotAllowedException extends ForbiddenOperationException {
    public GameNotAllowedException(String reason) {
        super(reason);
    }
}
