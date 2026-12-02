package com.utp.quesale.games.domain;

import com.utp.quesale.games.domain.aggregates.Game;
import com.utp.quesale.games.domain.events.GameUpdatedEvent;
import com.utp.quesale.games.domain.exceptions.GameFinishedException;
import com.utp.quesale.games.domain.exceptions.GameNotAllowedException;
import com.utp.quesale.games.domain.exceptions.NotYourTurnException;
import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.games.domain.valueobjects.GameType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    @Test
    @DisplayName("Empieza activa, con el turno de quien invita, y rechaza jugar contra uno mismo")
    void startsWithFirstPlayersTurn() {
        Game game = Game.start(GameType.TIC_TAC_TOE, 1L, 2L, NOW);

        assertEquals(GameStatus.ACTIVE, game.getStatus());
        assertEquals(1L, game.turnPlayerId());
        assertEquals(2L, game.opponentOf(1L));
        assertThrows(IllegalArgumentException.class, () -> Game.start(GameType.CHESS, 1L, 1L, NOW));
    }

    @Test
    @DisplayName("Siempre por turnos: jugar fuera de turno o sin ser jugador se rechaza")
    void enforcesTurns() {
        Game game = Game.start(GameType.TIC_TAC_TOE, 1L, 2L, NOW);

        assertThrows(NotYourTurnException.class, () -> game.play(2L, "0", NOW));
        assertThrows(GameNotAllowedException.class, () -> game.play(3L, "0", NOW));
        game.play(1L, "0", NOW);
        assertEquals(2L, game.turnPlayerId());
        assertThrows(NotYourTurnException.class, () -> game.play(1L, "1", NOW));
    }

    @Test
    @DisplayName("Una jugada inválida no cambia el estado ni el turno")
    void invalidMoveKeepsState() {
        Game game = Game.start(GameType.TIC_TAC_TOE, 1L, 2L, NOW);
        game.play(1L, "0", NOW);

        assertThrows(IllegalArgumentException.class, () -> game.play(2L, "0", NOW));
        assertEquals("X........", game.getState());
        assertEquals(2L, game.turnPlayerId());
    }

    @Test
    @DisplayName("Quien completa tres en línea gana y la partida se cierra")
    void winnerEndsTheGame() {
        Game game = Game.start(GameType.TIC_TAC_TOE, 1L, 2L, NOW);
        String[] moves = {"0", "3", "1", "4", "2"};
        for (int i = 0; i < moves.length; i++) game.play(i % 2 == 0 ? 1L : 2L, moves[i], NOW.plusSeconds(i));

        assertEquals(GameStatus.FINISHED, game.getStatus());
        assertEquals(1L, game.getWinnerId());
        assertNull(game.turnPlayerId());
        assertThrows(GameFinishedException.class, () -> game.play(2L, "5", NOW));
    }

    @Test
    @DisplayName("Rendirse da la victoria al otro")
    void forfeitGivesVictoryToOpponent() {
        Game game = Game.start(GameType.CHESS, 1L, 2L, NOW);

        game.forfeit(1L, NOW);

        assertEquals(GameStatus.FINISHED, game.getStatus());
        assertEquals(2L, game.getWinnerId());
        assertThrows(GameFinishedException.class, () -> game.forfeit(2L, NOW));
    }

    @Test
    @DisplayName("Salto a la cima: juega uno, luego el otro, y gana el puntaje mayor")
    void summitJumpFlow() {
        Game game = Game.start(GameType.SUMMIT_JUMP, 1L, 2L, NOW);

        game.play(1L, "800", NOW);
        assertEquals("800:-", game.getState());
        assertEquals(GameStatus.ACTIVE, game.getStatus());
        game.play(2L, "1300", NOW);

        assertEquals(GameStatus.FINISHED, game.getStatus());
        assertEquals(2L, game.getWinnerId());
        assertEquals("800:1300", game.getState());
    }

    @Test
    @DisplayName("Un empate cierra la partida sin ganador")
    void drawHasNoWinner() {
        Game game = Game.start(GameType.SUMMIT_JUMP, 1L, 2L, NOW);

        game.play(1L, "500", NOW);
        game.play(2L, "500", NOW);

        assertEquals(GameStatus.DRAW, game.getStatus());
        assertNull(game.getWinnerId());
    }

    @Test
    @DisplayName("Anuncia cada cambio con un evento y lista las jugadas solo a quien le toca")
    void announcesAndListsMoves() {
        Game saved = new Game(7L, GameType.TIC_TAC_TOE, 1L, 2L, GameStatus.ACTIVE, ".........", 0, null, NOW, NOW);

        saved.markAsUpdated();
        List<Object> events = saved.pullDomainEvents();

        assertEquals(1, events.size());
        GameUpdatedEvent event = (GameUpdatedEvent) events.get(0);
        assertEquals(7L, event.gameId());
        assertEquals(1L, event.turnPlayerId());
        assertEquals(9, saved.legalMovesFor(1L).size());
        assertTrue(saved.legalMovesFor(2L).isEmpty());
        assertThrows(IllegalStateException.class, () -> Game.start(GameType.CHESS, 1L, 2L, NOW).markAsUpdated());
    }
}
