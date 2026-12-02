package com.utp.quesale.games.domain.valueobjects;

import com.utp.quesale.games.domain.rules.ChessRules;
import com.utp.quesale.games.domain.rules.ConnectFourRules;
import com.utp.quesale.games.domain.rules.GameRules;
import com.utp.quesale.games.domain.rules.SummitJumpRules;
import com.utp.quesale.games.domain.rules.TicTacToeRules;

public enum GameType {
    TIC_TAC_TOE(new TicTacToeRules()),
    CONNECT_FOUR(new ConnectFourRules()),
    CHESS(new ChessRules()),
    SUMMIT_JUMP(new SummitJumpRules());

    private final GameRules rules;

    GameType(GameRules rules) {
        this.rules = rules;
    }

    public GameRules rules() {
        return rules;
    }
}
