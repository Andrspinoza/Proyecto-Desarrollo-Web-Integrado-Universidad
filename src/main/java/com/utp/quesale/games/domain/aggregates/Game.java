package com.utp.quesale.games.domain.aggregates;

import com.utp.quesale.games.domain.events.GameUpdatedEvent;
import com.utp.quesale.games.domain.exceptions.GameFinishedException;
import com.utp.quesale.games.domain.exceptions.GameNotAllowedException;
import com.utp.quesale.games.domain.exceptions.NotYourTurnException;
import com.utp.quesale.games.domain.rules.GameRules;
import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.games.domain.valueobjects.GameType;
import com.utp.quesale.shared.domain.model.aggregates.AbstractDomainAggregateRoot;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public class Game extends AbstractDomainAggregateRoot<Game> {
    private final Long id;
    private final GameType type;
    private final Long playerOneId;
    private final Long playerTwoId;
    private GameStatus status;
    private String state;
    private int turnIndex;
    private Long winnerId;
    private final Instant createdAt;
    private Instant updatedAt;

    public Game(Long id, GameType type, Long playerOneId, Long playerTwoId, GameStatus status, String state,
                int turnIndex, Long winnerId, Instant createdAt, Instant updatedAt) {
        if (type == null) throw new IllegalArgumentException("Game type is required");
        if (playerOneId == null || playerOneId <= 0) throw new IllegalArgumentException("Player one id must be positive");
        if (playerTwoId == null || playerTwoId <= 0) throw new IllegalArgumentException("Player two id must be positive");
        if (playerOneId.equals(playerTwoId)) throw new IllegalArgumentException("A game needs two different students");
        if (status == null) throw new IllegalArgumentException("Game status is required");
        if (state == null || state.isBlank()) throw new IllegalArgumentException("Game state is required");
        if (turnIndex != 0 && turnIndex != 1) throw new IllegalArgumentException("Turn index must be 0 or 1");
        if (createdAt == null || updatedAt == null) throw new IllegalArgumentException("Dates are required");
        this.id = id;
        this.type = type;
        this.playerOneId = playerOneId;
        this.playerTwoId = playerTwoId;
        this.status = status;
        this.state = state;
        this.turnIndex = turnIndex;
        this.winnerId = winnerId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Game start(GameType type, Long playerOneId, Long playerTwoId, Instant now) {
        return new Game(null, type, playerOneId, playerTwoId, GameStatus.ACTIVE, type.rules().initialState(), 0, null, now, now);
    }

    public void play(Long playerId, String move, Instant now) {
        requireActive();
        int index = indexOf(playerId);
        if (index != turnIndex) throw new NotYourTurnException();
        GameRules.MoveResult result = type.rules().apply(state, index, move == null ? "" : move);
        state = result.state();
        updatedAt = now;
        if (result.finished()) {
            winnerId = result.winnerIndex() == null ? null : playerAt(result.winnerIndex());
            status = winnerId == null ? GameStatus.DRAW : GameStatus.FINISHED;
        } else {
            turnIndex = 1 - turnIndex;
        }
    }

    public static Duration turnLimitOf(GameType type) {
        return type == GameType.SUMMIT_JUMP ? Duration.ofMinutes(10) : Duration.ofMinutes(3);
    }

    public Duration turnLimit() {
        return turnLimitOf(type);
    }

    public Instant turnDeadline() {
        return status == GameStatus.ACTIVE ? updatedAt.plus(turnLimit()) : null;
    }

    public boolean isTurnExpired(Instant now) {
        return status == GameStatus.ACTIVE && !now.isBefore(turnDeadline());
    }

    public void expireTurn(Instant now) {
        if (!isTurnExpired(now)) throw new IllegalStateException("The turn has not expired");
        winnerId = playerAt(1 - turnIndex);
        status = GameStatus.FINISHED;
        updatedAt = now;
    }

    public void forfeit(Long playerId, Instant now) {
        requireActive();
        int index = indexOf(playerId);
        winnerId = playerAt(1 - index);
        status = GameStatus.FINISHED;
        updatedAt = now;
    }

    public void markAsUpdated() {
        if (id == null) throw new IllegalStateException("Game must be saved before announcing it");
        registerDomainEvent(new GameUpdatedEvent(id, type, playerOneId, playerTwoId, status, state, turnPlayerId(),
                winnerId, updatedAt));
    }

    public boolean isParticipant(Long studentId) {
        return playerOneId.equals(studentId) || playerTwoId.equals(studentId);
    }

    public Long opponentOf(Long studentId) {
        return playerAt(1 - indexOf(studentId));
    }

    public Long turnPlayerId() {
        return status == GameStatus.ACTIVE ? playerAt(turnIndex) : null;
    }

    public List<String> legalMovesFor(Long studentId) {
        if (status != GameStatus.ACTIVE || !isParticipant(studentId)) return List.of();
        int index = indexOf(studentId);
        return index == turnIndex ? type.rules().legalMoves(state, index) : List.of();
    }

    private void requireActive() {
        if (status != GameStatus.ACTIVE) throw new GameFinishedException();
    }

    private int indexOf(Long playerId) {
        if (playerOneId.equals(playerId)) return 0;
        if (playerTwoId.equals(playerId)) return 1;
        throw new GameNotAllowedException("You are not a player of this game");
    }

    private Long playerAt(int index) {
        return index == 0 ? playerOneId : playerTwoId;
    }

    public Long getId() { return id; }
    public GameType getType() { return type; }
    public Long getPlayerOneId() { return playerOneId; }
    public Long getPlayerTwoId() { return playerTwoId; }
    public GameStatus getStatus() { return status; }
    public String getState() { return state; }
    public int getTurnIndex() { return turnIndex; }
    public Long getWinnerId() { return winnerId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
