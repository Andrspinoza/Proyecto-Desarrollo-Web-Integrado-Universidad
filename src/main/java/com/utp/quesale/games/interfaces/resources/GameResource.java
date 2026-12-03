package com.utp.quesale.games.interfaces.resources;

import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.games.domain.valueobjects.GameType;

import java.time.Instant;
import java.util.List;

public record GameResource(Long id, GameType type, Long playerOneId, Long playerTwoId, GameStatus status, String state,
                           Long turnPlayerId, Long winnerId, List<String> legalMoves, Instant updatedAt, Instant turnDeadline) {
}
