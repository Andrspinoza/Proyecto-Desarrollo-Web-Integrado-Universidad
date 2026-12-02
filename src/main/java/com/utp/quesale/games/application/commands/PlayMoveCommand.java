package com.utp.quesale.games.application.commands;

public record PlayMoveCommand(Long gameId, Long playerId, String move) {
}
