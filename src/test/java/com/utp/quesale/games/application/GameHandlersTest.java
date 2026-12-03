package com.utp.quesale.games.application;

import com.utp.quesale.connections.interfaces.acl.ConnectionsContextFacade;
import com.utp.quesale.games.application.commands.ForfeitGameCommand;
import com.utp.quesale.games.application.commands.PlayMoveCommand;
import com.utp.quesale.games.application.commands.StartGameCommand;
import com.utp.quesale.games.application.dtos.GameDto;
import com.utp.quesale.games.application.eventhandlers.GameUpdatedEventHandler;
import com.utp.quesale.games.application.handlers.commands.GameCommandHandler;
import com.utp.quesale.games.application.handlers.queries.GameQueryHandler;
import com.utp.quesale.games.application.queries.GetGameQuery;
import com.utp.quesale.games.application.queries.ListGamesQuery;
import com.utp.quesale.games.domain.aggregates.Game;
import com.utp.quesale.games.domain.events.GameUpdatedEvent;
import com.utp.quesale.games.domain.exceptions.ActiveGameAlreadyExistsException;
import com.utp.quesale.games.domain.exceptions.GameNotAllowedException;
import com.utp.quesale.games.domain.exceptions.GameNotFoundException;
import com.utp.quesale.games.domain.exceptions.NotYourTurnException;
import com.utp.quesale.games.domain.repositories.GameRepository;
import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.games.domain.valueobjects.GameType;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.shared.domain.events.DomainEventDispatcher;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureDisabledException;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class GameHandlersTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    private final Map<Long, Game> store = new LinkedHashMap<>();
    private final List<Object> published = new ArrayList<>();
    private final ConnectionsContextFacade connections = mock(ConnectionsContextFacade.class);
    private final ModerationContextFacade moderation = mock(ModerationContextFacade.class);
    private boolean enabled = true;
    private long sequence = 0;

    private final FeatureFlags features = new FeatureFlags() {
        public boolean isEnabled(Feature feature) { return enabled; }
        public Map<String, Boolean> snapshot() { return Map.of(); }
    };
    private final DomainEventDispatcher dispatcher = aggregate -> published.addAll(aggregate.pullDomainEvents());
    private Instant now = NOW;
    private final Clock clock = new Clock() {
        public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(java.time.ZoneId zone) { return this; }
        public Instant instant() { return now; }
    };

    private GameRepository games;
    private GameCommandHandler commands;
    private GameQueryHandler queries;

    @BeforeEach
    void setUp() {
        when(connections.areConnected(anyLong(), anyLong())).thenReturn(true);
        games = new GameRepository() {
            public Game save(Game game) {
                Game saved = game.getId() != null ? game : new Game(++sequence, game.getType(), game.getPlayerOneId(),
                        game.getPlayerTwoId(), game.getStatus(), game.getState(), game.getTurnIndex(), game.getWinnerId(),
                        game.getCreatedAt(), game.getUpdatedAt());
                store.put(saved.getId(), saved);
                return saved;
            }
            public Optional<Game> findById(Long id) { return Optional.ofNullable(store.get(id)); }
            public Optional<Game> findByIdForUpdate(Long id) { return findById(id); }
            public List<Game> findBetween(Long a, Long b, int limit) {
                return store.values().stream().filter(g -> g.isParticipant(a) && g.isParticipant(b)).limit(limit).toList();
            }
            public List<Game> findActiveUpdatedBefore(Instant before, int limit) {
                return store.values().stream().filter(g -> g.getStatus() == GameStatus.ACTIVE && g.getUpdatedAt().isBefore(before)).limit(limit).toList();
            }
            public boolean existsActiveBetween(Long a, Long b, GameType type) {
                return store.values().stream().anyMatch(g -> g.isParticipant(a) && g.isParticipant(b)
                        && g.getType() == type && g.getStatus() == GameStatus.ACTIVE);
            }
        };
        commands = new GameCommandHandler(games, connections, moderation, features, dispatcher, clock);
        queries = new GameQueryHandler(games, features);
    }

    @Test
    @DisplayName("Con la función apagada no se puede empezar, jugar ni consultar")
    void offWhenFeatureDisabled() {
        enabled = false;

        assertThrows(FeatureDisabledException.class, () -> commands.start(new StartGameCommand(1L, 2L, GameType.CHESS)));
        assertThrows(FeatureDisabledException.class, () -> commands.play(new PlayMoveCommand(1L, 1L, "0")));
        assertThrows(FeatureDisabledException.class, () -> queries.handle(new GetGameQuery(1L, 1L)));
    }

    @Test
    @DisplayName("Solo se juega con conexiones, sin bloqueo, sin uno mismo y sin repetir una partida activa del mismo juego")
    void startRules() {
        when(connections.areConnected(1L, 3L)).thenReturn(false);
        when(moderation.isBlocked(1L, 4L)).thenReturn(true);

        assertThrows(GameNotAllowedException.class, () -> commands.start(new StartGameCommand(1L, 3L, GameType.CHESS)));
        assertThrows(GameNotAllowedException.class, () -> commands.start(new StartGameCommand(1L, 4L, GameType.CHESS)));
        assertThrows(IllegalArgumentException.class, () -> commands.start(new StartGameCommand(1L, 1L, GameType.CHESS)));
        commands.start(new StartGameCommand(1L, 2L, GameType.CHESS));
        assertThrows(ActiveGameAlreadyExistsException.class, () -> commands.start(new StartGameCommand(2L, 1L, GameType.CHESS)));
        assertDoesNotThrow(() -> commands.start(new StartGameCommand(2L, 1L, GameType.TIC_TAC_TOE)));
    }

    @Test
    @DisplayName("Empieza con el turno de quien invita, valida el servidor y anuncia cada cambio")
    void playsByTurnsAndAnnounces() {
        GameDto started = commands.start(new StartGameCommand(1L, 2L, GameType.TIC_TAC_TOE));

        assertEquals(1L, started.turnPlayerId());
        assertEquals(9, started.legalMoves().size());
        assertThrows(NotYourTurnException.class, () -> commands.play(new PlayMoveCommand(started.id(), 2L, "0")));
        GameDto after = commands.play(new PlayMoveCommand(started.id(), 1L, "4"));

        assertEquals(2L, after.turnPlayerId());
        assertTrue(after.legalMoves().isEmpty());
        assertEquals("....X....", after.state());
        assertEquals(2, published.size());
        assertThrows(IllegalArgumentException.class, () -> commands.play(new PlayMoveCommand(started.id(), 2L, "4")));
    }

    @Test
    @DisplayName("Si luego se bloquean o dejan de ser conexión, ya no pueden mover")
    void blockStopsMoves() {
        GameDto started = commands.start(new StartGameCommand(1L, 2L, GameType.CONNECT_FOUR));
        when(moderation.isBlocked(1L, 2L)).thenReturn(true);

        assertThrows(GameNotAllowedException.class, () -> commands.play(new PlayMoveCommand(started.id(), 1L, "0")));
    }

    @Test
    @DisplayName("Un tercero no ve ni toca la partida; rendirse da la victoria al otro")
    void outsidersAndForfeit() {
        GameDto started = commands.start(new StartGameCommand(1L, 2L, GameType.CHESS));

        assertThrows(GameNotFoundException.class, () -> commands.play(new PlayMoveCommand(started.id(), 3L, "e2e4")));
        assertThrows(GameNotFoundException.class, () -> queries.handle(new GetGameQuery(started.id(), 3L)));
        assertThrows(GameNotFoundException.class, () -> commands.forfeit(new ForfeitGameCommand(99L, 1L)));
        GameDto finished = commands.forfeit(new ForfeitGameCommand(started.id(), 1L));

        assertEquals(GameStatus.FINISHED, finished.status());
        assertEquals(2L, finished.winnerId());
    }

    @Test
    @DisplayName("Salto a la cima de punta a punta y listado de partidas entre dos")
    void summitJumpAndListing() {
        GameDto started = commands.start(new StartGameCommand(1L, 2L, GameType.SUMMIT_JUMP));
        commands.play(new PlayMoveCommand(started.id(), 1L, "700"));
        GameDto finished = commands.play(new PlayMoveCommand(started.id(), 2L, "1000"));

        assertEquals(2L, finished.winnerId());
        assertEquals("700:1000", finished.state());
        assertEquals(1, queries.handle(new ListGamesQuery(1L, 2L)).size());
        assertEquals(started.id(), queries.handle(new GetGameQuery(started.id(), 2L)).id());
    }

    @Test
    @DisplayName("Cada jugador recibe por WebSocket su propia vista, con sus jugadas solo si le toca")
    void pushesToBothPlayers() {
        SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
        GameUpdatedEvent event = new GameUpdatedEvent(5L, GameType.TIC_TAC_TOE, 1L, 2L, GameStatus.ACTIVE, "X........",
                2L, null, NOW);

        new GameUpdatedEventHandler(template).on(event);

        verify(template).convertAndSendToUser(eq("1"), eq("/queue/games"), argThat((Object p) -> ((GameDto) p).legalMoves().isEmpty()));
        verify(template).convertAndSendToUser(eq("2"), eq("/queue/games"), argThat((Object p) -> ((GameDto) p).legalMoves().size() == 8));
        verify(template, times(2)).convertAndSendToUser(any(), any(), any(Object.class));
    }

    @Test
    @DisplayName("Si quien tiene el turno no juega en 3 minutos, pierde por tiempo; el barrido lo cierra y avisa")
    void turnExpiresAfterThreeMinutes() {
        GameDto started = commands.start(new StartGameCommand(1L, 2L, GameType.TIC_TAC_TOE));
        assertEquals(NOW.plusSeconds(180), started.turnDeadline());
        now = NOW.plusSeconds(179);
        assertEquals(0, commands.expireOverdue());
        now = NOW.plusSeconds(181);
        int before = published.size();

        assertEquals(1, commands.expireOverdue());
        GameDto finished = queries.handle(new GetGameQuery(started.id(), 1L));
        assertEquals(GameStatus.FINISHED, finished.status());
        assertEquals(2L, finished.winnerId());
        assertNull(finished.turnDeadline());
        assertEquals(before + 1, published.size());
    }

    @Test
    @DisplayName("Jugar con el turno vencido no mueve: cierra la partida por tiempo; salto a la cima da 10 minutos")
    void playingAfterDeadlineEndsTheGame() {
        GameDto started = commands.start(new StartGameCommand(1L, 2L, GameType.CONNECT_FOUR));
        now = NOW.plusSeconds(200);

        GameDto result = commands.play(new PlayMoveCommand(started.id(), 1L, "3"));

        assertEquals(GameStatus.FINISHED, result.status());
        assertEquals(2L, result.winnerId());
        now = NOW;
        GameDto summit = commands.start(new StartGameCommand(1L, 2L, GameType.SUMMIT_JUMP));
        assertEquals(NOW.plusSeconds(600), summit.turnDeadline());
    }
}
