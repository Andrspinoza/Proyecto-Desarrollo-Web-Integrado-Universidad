package com.utp.quesale.games.domain.events;

import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.games.domain.valueobjects.GameType;

import java.time.Instant;

public record GameUpdatedEvent(Long gameId, GameType type, Long playerOneId, Long playerTwoId, GameStatus status,
                               String state, Long turnPlayerId, Long winnerId, Instant occurredAt) {
}
