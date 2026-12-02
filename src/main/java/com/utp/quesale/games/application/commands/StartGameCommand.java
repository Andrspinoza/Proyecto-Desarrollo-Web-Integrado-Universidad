package com.utp.quesale.games.application.commands;

import com.utp.quesale.games.domain.valueobjects.GameType;

public record StartGameCommand(Long requesterId, Long opponentId, GameType type) {
}
