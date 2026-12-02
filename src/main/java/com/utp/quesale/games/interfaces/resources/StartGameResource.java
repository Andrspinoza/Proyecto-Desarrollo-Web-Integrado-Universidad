package com.utp.quesale.games.interfaces.resources;

import com.utp.quesale.games.domain.valueobjects.GameType;
import jakarta.validation.constraints.NotNull;

public record StartGameResource(@NotNull Long opponentId, @NotNull GameType type) {
}
