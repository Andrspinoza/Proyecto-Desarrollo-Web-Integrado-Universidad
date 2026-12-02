package com.utp.quesale.games.domain.rules;

import java.util.List;

public interface GameRules {
    String initialState();

    MoveResult apply(String state, int playerIndex, String move);

    default List<String> legalMoves(String state, int playerIndex) {
        return List.of();
    }

    record MoveResult(String state, boolean finished, Integer winnerIndex) {
        public static MoveResult going(String state) {
            return new MoveResult(state, false, null);
        }

        public static MoveResult won(String state, int winnerIndex) {
            return new MoveResult(state, true, winnerIndex);
        }

        public static MoveResult drawn(String state) {
            return new MoveResult(state, true, null);
        }
    }
}
