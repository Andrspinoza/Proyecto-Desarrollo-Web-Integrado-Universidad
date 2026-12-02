package com.utp.quesale.confessions.interfaces;

import com.utp.quesale.confessions.application.commands.PublishConfessionCommand;
import com.utp.quesale.confessions.application.commands.RemoveConfessionCommand;
import com.utp.quesale.confessions.application.commands.ReplyCommand;
import com.utp.quesale.confessions.application.commands.ReportContentCommand;
import com.utp.quesale.confessions.application.dtos.ConfessionDetailDto;
import com.utp.quesale.confessions.application.dtos.ConfessionDto;
import com.utp.quesale.confessions.application.dtos.ReplyDto;
import com.utp.quesale.confessions.application.handlers.commands.ConfessionCommandHandler;
import com.utp.quesale.confessions.application.handlers.queries.ConfessionQueryHandler;
import com.utp.quesale.confessions.application.queries.GetConfessionFeedQuery;
import com.utp.quesale.confessions.application.queries.GetConfessionQuery;
import com.utp.quesale.confessions.domain.exceptions.ConfessionNotFoundException;
import com.utp.quesale.confessions.domain.exceptions.DailyLimitReachedException;
import com.utp.quesale.confessions.domain.exceptions.UnsafeConfessionException;
import com.utp.quesale.confessions.domain.valueobjects.ReportReason;
import com.utp.quesale.confessions.domain.valueobjects.ReportTarget;
import com.utp.quesale.confessions.interfaces.controllers.ConfessionsController;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ConfessionsControllerTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final ConfessionDto CONFESSION = new ConfessionDto(5L, "Texto de la confesion", NOW, 2, false);

    private final ConfessionCommandHandler commands = mock(ConfessionCommandHandler.class);
    private final ConfessionQueryHandler queries = mock(ConfessionQueryHandler.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new ConfessionsController(commands, queries))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("POST publica y responde 201 con Location, sin devolver ningun dato del autor")
    void publishes() throws Exception {
        when(commands.publish(new PublishConfessionCommand(1L, "Texto de la confesion"))).thenReturn(5L);

        mockMvc.perform(post("/api/v1/confessions").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Texto de la confesion\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/confessions/5"))
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("El muro y el detalle no incluyen el identificador del autor")
    void feedAndDetailHaveNoAuthor() throws Exception {
        when(queries.handle(new GetConfessionFeedQuery(2L))).thenReturn(List.of(CONFESSION));
        when(queries.handle(new GetConfessionQuery(5L, 2L))).thenReturn(new ConfessionDetailDto(CONFESSION,
                List.of(new ReplyDto(9L, "Animo", NOW, "Ana", false))));

        mockMvc.perform(get("/api/v1/confessions").header("X-Student-Id", 2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].replyCount").value(2))
                .andExpect(jsonPath("$[0].authorId").doesNotExist())
                .andExpect(jsonPath("$[0].mine").value(false));
        mockMvc.perform(get("/api/v1/confessions/5").header("X-Student-Id", 2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.replies[0].revealedName").value("Ana"))
                .andExpect(jsonPath("$.replies[0].authorId").doesNotExist());
    }

    @Test
    @DisplayName("Valida el cuerpo y mapea los errores de seguridad y de limite")
    void validatesAndMapsErrors() throws Exception {
        mockMvc.perform(post("/api/v1/confessions").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"text\":\" \"}")).andExpect(status().isBadRequest());
        when(commands.publish(new PublishConfessionCommand(1L, "texto con puta aqui"))).thenThrow(new UnsafeConfessionException("no"));
        when(commands.publish(new PublishConfessionCommand(1L, "una cuarta confesion"))).thenThrow(new DailyLimitReachedException(3));
        when(queries.handle(new GetConfessionQuery(99L, 1L))).thenThrow(new ConfessionNotFoundException(99L));

        mockMvc.perform(post("/api/v1/confessions").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"text\":\"texto con puta aqui\"}")).andExpect(status().isConflict());
        mockMvc.perform(post("/api/v1/confessions").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"text\":\"una cuarta confesion\"}")).andExpect(status().isConflict());
        mockMvc.perform(get("/api/v1/confessions/99").header("X-Student-Id", 1)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Responder, revelarse, reportar y retirar mandan los comandos correctos")
    void repliesReportsAndRemoves() throws Exception {
        mockMvc.perform(post("/api/v1/confessions/5/replies").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"text\":\"Soy yo\",\"reveal\":true}")).andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/confessions/5/reports").header("X-Student-Id", 2).contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"HARASSMENT\"}")).andExpect(status().isNoContent());
        mockMvc.perform(post("/api/v1/confessions/replies/9/reports").header("X-Student-Id", 2).contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"HATE\"}")).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/v1/confessions/5").header("X-Student-Id", 1)).andExpect(status().isNoContent());

        verify(commands).reply(new ReplyCommand(5L, 1L, "Soy yo", true));
        verify(commands).report(new ReportContentCommand(ReportTarget.CONFESSION, 5L, 2L, ReportReason.HARASSMENT));
        verify(commands).report(new ReportContentCommand(ReportTarget.REPLY, 9L, 2L, ReportReason.HATE));
        verify(commands).remove(new RemoveConfessionCommand(5L, 1L));
    }
}
