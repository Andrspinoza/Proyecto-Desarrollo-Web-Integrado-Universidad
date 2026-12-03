package com.utp.quesale.games.interfaces.assemblers;

import com.utp.quesale.games.application.dtos.GameDto;
import com.utp.quesale.games.interfaces.resources.GameResource;

public final class GameResourceAssembler {
    private GameResourceAssembler() {
    }

    public static GameResource toResource(GameDto dto) {
        return new GameResource(dto.id(), dto.type(), dto.playerOneId(), dto.playerTwoId(), dto.status(), dto.state(),
                dto.turnPlayerId(), dto.winnerId(), dto.legalMoves(), dto.updatedAt(), dto.turnDeadline());
    }
}
