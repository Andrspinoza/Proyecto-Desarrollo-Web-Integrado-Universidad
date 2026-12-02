package com.utp.quesale.games.domain.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChessRulesTest {
    private final ChessRules rules = new ChessRules();

    private static long perft(ChessRules.Position position, int depth) {
        if (depth == 0) return 1;
        long total = 0;
        for (ChessRules.Move move : position.legalMoves()) total += perft(position.play(move), depth - 1);
        return total;
    }

    private static long perft(String fen, int depth) {
        return perft(ChessRules.Position.parse(fen), depth);
    }

    @Test
    @DisplayName("Desde la posición inicial hay 20, 400 y 8902 jugadas a profundidad 1, 2 y 3")
    void startingPositionCounts() {
        assertEquals(20, perft(ChessRules.START, 1));
        assertEquals(400, perft(ChessRules.START, 2));
        assertEquals(8902, perft(ChessRules.START, 3));
    }

    @Test
    @DisplayName("Enroques, clavadas y capturas pasan las posiciones de referencia")
    void referencePositions() {
        String kiwipete = "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1";
        assertEquals(48, perft(kiwipete, 1));
        assertEquals(2039, perft(kiwipete, 2));
        String enPassantEndgame = "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1";
        assertEquals(14, perft(enPassantEndgame, 1));
        assertEquals(191, perft(enPassantEndgame, 2));
        assertEquals(2812, perft(enPassantEndgame, 3));
        String promotions = "rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8";
        assertEquals(44, perft(promotions, 1));
        assertEquals(1486, perft(promotions, 2));
    }

    @Test
    @DisplayName("Mueve un peón y deja el turno al negro")
    void movesAPawn() {
        GameRules.MoveResult result = rules.apply(ChessRules.START, 0, "e2e4");

        assertFalse(result.finished());
        assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1", result.state());
    }

    @Test
    @DisplayName("Rechaza una jugada ilegal, un formato inválido y mover fuera de turno")
    void rejectsBadMoves() {
        assertThrows(IllegalArgumentException.class, () -> rules.apply(ChessRules.START, 0, "e2e5"));
        assertThrows(IllegalArgumentException.class, () -> rules.apply(ChessRules.START, 0, "hola"));
        assertThrows(IllegalArgumentException.class, () -> rules.apply(ChessRules.START, 1, "e7e5"));
        assertThrows(IllegalArgumentException.class, () -> rules.apply(ChessRules.START, 0, "e9e4"));
    }

    @Test
    @DisplayName("El mate del pastor termina la partida y gana el blanco")
    void scholarsMate() {
        String state = ChessRules.START;
        String[] moves = {"e2e4", "e7e5", "f1c4", "b8c6", "d1h5", "g8f6", "h5f7"};
        GameRules.MoveResult result = null;
        for (int i = 0; i < moves.length; i++) {
            result = rules.apply(state, i % 2, moves[i]);
            state = result.state();
        }

        assertTrue(result.finished());
        assertEquals(0, result.winnerIndex());
    }

    @Test
    @DisplayName("Un rey ahogado es tablas")
    void stalemateIsADraw() {
        GameRules.MoveResult result = rules.apply("7k/5K2/8/6Q1/8/8/8/8 w - - 0 1", 0, "g5g6");

        assertTrue(result.finished());
        assertNull(result.winnerIndex());
    }

    @Test
    @DisplayName("La promoción usa la pieza pedida y reina por defecto")
    void promotion() {
        String state = "8/P6k/8/8/8/8/8/K7 w - - 0 1";

        assertTrue(rules.apply(state, 0, "a7a8n").state().startsWith("N7/"));
        assertTrue(rules.apply(state, 0, "a7a8").state().startsWith("Q7/"));
    }

    @Test
    @DisplayName("Enroca moviendo la torre y quita el derecho al enrocar")
    void castling() {
        GameRules.MoveResult result = rules.apply("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1", 0, "e1g1");

        assertEquals("r3k2r/8/8/8/8/8/8/R4RK1 b kq - 1 1", result.state());
    }

    @Test
    @DisplayName("Con solo reyes y un caballo es tablas por material insuficiente")
    void insufficientMaterial() {
        GameRules.MoveResult result = rules.apply("7k/8/8/8/8/8/8/K1N5 w - - 0 1", 0, "a1a2");

        assertTrue(result.finished());
        assertNull(result.winnerIndex());
    }

    @Test
    @DisplayName("Lista las jugadas legales solo para el color que tiene el turno")
    void listsLegalMoves() {
        assertEquals(20, rules.legalMoves(ChessRules.START, 0).size());
        assertTrue(rules.legalMoves(ChessRules.START, 1).isEmpty());
    }
}
