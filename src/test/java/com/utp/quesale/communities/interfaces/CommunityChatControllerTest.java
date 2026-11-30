package com.utp.quesale.communities.interfaces;

import com.utp.quesale.communities.application.commands.SendCommunityChatMessageCommand;
import com.utp.quesale.communities.application.dtos.CommunityChatMessageDto;
import com.utp.quesale.communities.application.handlers.commands.CommunityChatCommandHandler;
import com.utp.quesale.communities.application.handlers.queries.ListCommunityChatQueryHandler;
import com.utp.quesale.communities.application.queries.ListCommunityChatQuery;
import com.utp.quesale.communities.domain.exceptions.NotMemberException;
import com.utp.quesale.communities.interfaces.controllers.CommunityChatController;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CommunityChatControllerTest {

    private static final Instant NOW = Instant.parse("2026-11-30T12:00:00Z");

    private final CommunityChatCommandHandler commandHandler = mock(CommunityChatCommandHandler.class);
    private final ListCommunityChatQueryHandler queryHandler = mock(ListCommunityChatQueryHandler.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new CommunityChatController(commandHandler, queryHandler))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("POST envía el mensaje con el estudiante del header y responde 201")
    void sendsMessage() throws Exception {
        when(commandHandler.handle(any(SendCommunityChatMessageCommand.class)))
                .thenReturn(new CommunityChatMessageDto(7L, 5L, 11L, "Hola", NOW));

        mockMvc.perform(post("/api/v1/communities/5/chat").header("X-Student-Id", "11")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Hola\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/communities/5/chat"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.authorId").value(11));

        verify(commandHandler).handle(new SendCommunityChatMessageCommand(5L, 11L, "Hola"));
    }

    @Test
    @DisplayName("POST vacío o de más de 500 caracteres responde 400")
    void rejectsInvalidContent() throws Exception {
        mockMvc.perform(post("/api/v1/communities/5/chat").header("X-Student-Id", "11")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\" \"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/communities/5/chat").header("X-Student-Id", "11")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"" + "a".repeat(501) + "\"}"))
                .andExpect(status().isBadRequest());
        verify(commandHandler, never()).handle(any());
    }

    @Test
    @DisplayName("GET devuelve el historial del chat")
    void returnsHistory() throws Exception {
        when(queryHandler.handle(new ListCommunityChatQuery(5L, 11L)))
                .thenReturn(List.of(new CommunityChatMessageDto(7L, 5L, 10L, "Hola", NOW)));

        mockMvc.perform(get("/api/v1/communities/5/chat").header("X-Student-Id", "11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content").value("Hola"));
    }

    @Test
    @DisplayName("Quien no es miembro recibe un error y no ve el chat")
    void nonMemberIsRejected() throws Exception {
        when(queryHandler.handle(new ListCommunityChatQuery(5L, 99L))).thenThrow(new NotMemberException(99L));

        mockMvc.perform(get("/api/v1/communities/5/chat").header("X-Student-Id", "99"))
                .andExpect(status().is4xxClientError());
    }
}
