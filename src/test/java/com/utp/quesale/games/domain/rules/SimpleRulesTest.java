package com.utp.quesale.games.domain.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimpleRulesTest {
    private final TicTacToeRules tictactoe = new TicTacToeRules();
    private final ConnectFourRules connectFour = new ConnectFourRules();
    private final SummitJumpRules summit = new SummitJumpRules();

    @Test
    @DisplayName("Michi: tres en línea gana y una celda ocupada se rechaza")
    void ticTacToeWins() {
        String state = tictactoe.initialState();
        int[] moves = {0, 3, 1, 4, 2};
        GameRules.MoveResult result = null;
        for (int i = 0; i < moves.length; i++) {
            result = tictactoe.apply(state, i % 2, String.valueOf(moves[i]));
            state = result.state();
        }

        assertTrue(result.finished());
        assertEquals(0, result.winnerIndex());
        assertThrows(IllegalArgumentException.class, () -> tictactoe.apply("X........", 1, "0"));
        assertThrows(IllegalArgumentException.class, () -> tictactoe.apply(tictactoe.initialState(), 0, "9"));
        assertThrows(IllegalArgumentException.class, () -> tictactoe.apply(tictactoe.initialState(), 0, "x"));
    }

    @Test
    @DisplayName("Michi: el tablero lleno sin línea es empate")
    void ticTacToeDraw() {
        String state = "XOXXOOOX.";

        GameRules.MoveResult result = tictactoe.apply(state, 0, "8");

        assertTrue(result.finished());
        assertNull(result.winnerIndex());
        assertEquals(1, tictactoe.legalMoves(state, 0).size());
    }

    @Test
    @DisplayName("Cuatro en línea: las fichas caen y cuatro seguidas ganan")
    void connectFourWins() {
        String state = connectFour.initialState();
        String[] moves = {"0", "1", "0", "1", "0", "1", "0"};
        GameRules.MoveResult result = null;
        for (int i = 0; i < moves.length; i++) {
            result = connectFour.apply(state, i % 2, moves[i]);
            state = result.state();
        }

        assertTrue(result.finished());
        assertEquals(0, result.winnerIndex());
        assertEquals('R', state.charAt(5 * 7));
    }

    @Test
    @DisplayName("Cuatro en línea: gana en diagonal y rechaza una columna llena o inválida")
    void connectFourDiagonalAndFullColumn() {
        String state = connectFour.initialState();
        String[] moves = {"0", "1", "1", "2", "2", "3", "2", "3", "3", "6", "3"};
        GameRules.MoveResult result = null;
        for (int i = 0; i < moves.length; i++) {
            result = connectFour.apply(state, i % 2, moves[i]);
            state = result.state();
        }
        assertTrue(result.finished());
        assertEquals(0, result.winnerIndex());

        String full = "R".repeat(7) + ".".repeat(0) + "Y".repeat(35);
        assertThrows(IllegalArgumentException.class, () -> connectFour.apply(full, 0, "0"));
        assertThrows(IllegalArgumentException.class, () -> connectFour.apply(connectFour.initialState(), 0, "7"));
    }

    @Test
    @DisplayName("Salto a la cima: juega uno, el otro intenta superarlo y gana el puntaje mayor")
    void summitJump() {
        GameRules.MoveResult first = summit.apply(summit.initialState(), 0, "1200");
        assertFalse(first.finished());
        assertEquals("1200:-", first.state());

        GameRules.MoveResult second = summit.apply(first.state(), 1, "1500");
        assertTrue(second.finished());
        assertEquals(1, second.winnerIndex());

        assertEquals(0, summit.apply("1200:-", 1, "900").winnerIndex());
        assertNull(summit.apply("1200:-", 1, "1200").winnerIndex());
    }

    @Test
    @DisplayName("Salto a la cima: rechaza puntajes negativos, enormes o que no son número")
    void summitJumpRejectsBadScores() {
        assertThrows(IllegalArgumentException.class, () -> summit.apply("-:-", 0, "-1"));
        assertThrows(IllegalArgumentException.class, () -> summit.apply("-:-", 0, "1000001"));
        assertThrows(IllegalArgumentException.class, () -> summit.apply("-:-", 0, "muchos"));
    }
}
