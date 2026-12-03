package com.utp.quesale.games.application.dtos;

import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.games.domain.valueobjects.GameType;

import java.time.Instant;
import java.util.List;

public record GameDto(Long id, GameType type, Long playerOneId, Long playerTwoId, GameStatus status, String state,
                      Long turnPlayerId, Long winnerId, List<String> legalMoves, Instant updatedAt, Instant turnDeadline) {
}
