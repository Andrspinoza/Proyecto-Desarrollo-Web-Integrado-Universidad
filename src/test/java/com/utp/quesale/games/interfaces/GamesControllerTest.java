package com.utp.quesale.games.interfaces;

import com.utp.quesale.games.application.commands.ForfeitGameCommand;
import com.utp.quesale.games.application.commands.PlayMoveCommand;
import com.utp.quesale.games.application.commands.StartGameCommand;
import com.utp.quesale.games.application.dtos.GameDto;
import com.utp.quesale.games.application.handlers.commands.GameCommandHandler;
import com.utp.quesale.games.application.handlers.queries.GameQueryHandler;
import com.utp.quesale.games.application.queries.GetGameQuery;
import com.utp.quesale.games.application.queries.ListGamesQuery;
import com.utp.quesale.games.domain.exceptions.ActiveGameAlreadyExistsException;
import com.utp.quesale.games.domain.exceptions.GameNotAllowedException;
import com.utp.quesale.games.domain.exceptions.GameNotFoundException;
import com.utp.quesale.games.domain.exceptions.NotYourTurnException;
import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.games.domain.valueobjects.GameType;
import com.utp.quesale.games.interfaces.controllers.GamesController;
import com.utp.quesale.shared.interfaces.rest.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GamesControllerTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final GameDto GAME = new GameDto(7L, GameType.TIC_TAC_TOE, 1L, 2L, GameStatus.ACTIVE, ".........",
            1L, null, List.of("0", "1"), NOW, NOW.plusSeconds(180));

    private final GameCommandHandler commands = mock(GameCommandHandler.class);
    private final GameQueryHandler queries = mock(GameQueryHandler.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new GamesController(commands, queries))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("POST invita a jugar y responde 201 con Location y las jugadas legales")
    void startsGame() throws Exception {
        when(commands.start(new StartGameCommand(1L, 2L, GameType.TIC_TAC_TOE))).thenReturn(GAME);

        mockMvc.perform(post("/api/v1/games").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"opponentId\":2,\"type\":\"TIC_TAC_TOE\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/games/7"))
                .andExpect(jsonPath("$.turnPlayerId").value(1))
                .andExpect(jsonPath("$.legalMoves[1]").value("1"));
    }

    @Test
    @DisplayName("Rechaza un cuerpo incompleto o un juego que no existe")
    void validatesBody() throws Exception {
        mockMvc.perform(post("/api/v1/games").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"CHESS\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/games").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"opponentId\":2,\"type\":\"POKER\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/games/7/moves").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"move\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST de una jugada la manda al servidor con el estudiante del header")
    void playsMove() throws Exception {
        when(commands.play(new PlayMoveCommand(7L, 1L, "4"))).thenReturn(GAME);

        mockMvc.perform(post("/api/v1/games/7/moves").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"move\":\"4\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    @DisplayName("Fuera de turno 409, sin permiso 403, repetida 409, inexistente 404 y jugada inválida 400")
    void mapsErrors() throws Exception {
        when(commands.play(new PlayMoveCommand(7L, 2L, "0"))).thenThrow(new NotYourTurnException());
        when(commands.play(new PlayMoveCommand(7L, 1L, "9"))).thenThrow(new IllegalArgumentException("bad"));
        when(commands.start(new StartGameCommand(1L, 3L, GameType.CHESS))).thenThrow(new GameNotAllowedException("no"));
        when(commands.start(new StartGameCommand(1L, 2L, GameType.CHESS))).thenThrow(new ActiveGameAlreadyExistsException());
        when(queries.handle(new GetGameQuery(99L, 1L))).thenThrow(new GameNotFoundException(99L));

        mockMvc.perform(post("/api/v1/games/7/moves").header("X-Student-Id", 2).contentType(MediaType.APPLICATION_JSON)
                .content("{\"move\":\"0\"}")).andExpect(status().isConflict());
        mockMvc.perform(post("/api/v1/games/7/moves").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"move\":\"9\"}")).andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/games").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"opponentId\":3,\"type\":\"CHESS\"}")).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/games").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"opponentId\":2,\"type\":\"CHESS\"}")).andExpect(status().isConflict());
        mockMvc.perform(get("/api/v1/games/99").header("X-Student-Id", 1)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET lista las partidas con otra persona, GET por id la trae y forfeit la cierra")
    void listsGetsAndForfeits() throws Exception {
        when(queries.handle(new ListGamesQuery(1L, 2L))).thenReturn(List.of(GAME));
        when(queries.handle(new GetGameQuery(7L, 1L))).thenReturn(GAME);
        when(commands.forfeit(new ForfeitGameCommand(7L, 1L))).thenReturn(new GameDto(7L, GameType.TIC_TAC_TOE, 1L, 2L,
                GameStatus.FINISHED, ".........", null, 2L, List.of(), NOW, null));

        mockMvc.perform(get("/api/v1/games").param("with", "2").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7));
        mockMvc.perform(get("/api/v1/games/7").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("TIC_TAC_TOE"));
        mockMvc.perform(post("/api/v1/games/7/forfeit").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.winnerId").value(2))
                .andExpect(jsonPath("$.status").value("FINISHED"));
    }
}
