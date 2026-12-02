package com.utp.quesale.games.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.ResourceNotFoundException;

public class GameNotFoundException extends ResourceNotFoundException {
    public GameNotFoundException(Long gameId) {
        super("Game not found: " + gameId);
    }
}
