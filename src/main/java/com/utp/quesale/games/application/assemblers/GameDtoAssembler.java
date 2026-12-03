package com.utp.quesale.games.application.assemblers;

import com.utp.quesale.games.application.dtos.GameDto;
import com.utp.quesale.games.domain.aggregates.Game;
import com.utp.quesale.games.domain.events.GameUpdatedEvent;
import com.utp.quesale.games.domain.valueobjects.GameStatus;

import java.util.List;

public final class GameDtoAssembler {
    private GameDtoAssembler() {
    }

    public static GameDto toDto(Game game, Long viewerId) {
        return new GameDto(game.getId(), game.getType(), game.getPlayerOneId(), game.getPlayerTwoId(), game.getStatus(),
                game.getState(), game.turnPlayerId(), game.getWinnerId(), game.legalMovesFor(viewerId), game.getUpdatedAt(), game.turnDeadline());
    }

    public static GameDto toDto(GameUpdatedEvent event, Long viewerId) {
        boolean viewersTurn = event.status() == GameStatus.ACTIVE && viewerId.equals(event.turnPlayerId());
        List<String> moves = viewersTurn
                ? event.type().rules().legalMoves(event.state(), viewerId.equals(event.playerOneId()) ? 0 : 1)
                : List.of();
        return new GameDto(event.gameId(), event.type(), event.playerOneId(), event.playerTwoId(), event.status(),
                event.state(), event.turnPlayerId(), event.winnerId(), moves, event.occurredAt(),
                event.status() == GameStatus.ACTIVE ? event.occurredAt().plus(Game.turnLimitOf(event.type())) : null);
    }
}
