package com.utp.quesale.chatextras.interfaces;

import com.utp.quesale.chatextras.application.dtos.ChatMediaDto;
import com.utp.quesale.chatextras.application.dtos.ReactionDto;
import com.utp.quesale.chatextras.application.handlers.ChatExtrasHandler;
import com.utp.quesale.chatextras.domain.exceptions.ChatNotAllowedException;
import com.utp.quesale.chatextras.domain.exceptions.PhotoAlreadyViewedException;
import com.utp.quesale.chatextras.domain.valueobjects.MediaKind;
import com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget;
import com.utp.quesale.chatextras.interfaces.controllers.ChatExtrasController;
import com.utp.quesale.shared.interfaces.rest.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ChatExtrasControllerTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 1, 2};
    private static final ChatMediaDto STICKER = new ChatMediaDto(5L, 1L, 2L, MediaKind.STICKER, "fire", false, true, NOW);

    private final ChatExtrasHandler handler = mock(ChatExtrasHandler.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new ChatExtrasController(handler))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("El catalogo lista los stickers y las reacciones")
    void catalog() throws Exception {
        mockMvc.perform(get("/api/v1/chat-extras/catalog").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stickers.length()").value(12))
                .andExpect(jsonPath("$.reactions.length()").value(6));
    }

    @Test
    @DisplayName("Enviar un sticker responde 201 y valida el cuerpo")
    void sendsSticker() throws Exception {
        when(handler.sendSticker(1L, 2L, "fire")).thenReturn(STICKER);

        mockMvc.perform(post("/api/v1/chat-extras/stickers").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"recipientId\":2,\"code\":\"fire\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stickerCode").value("fire"));
        mockMvc.perform(post("/api/v1/chat-extras/stickers").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"fire\"}")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("La nota de voz y la foto se suben como archivo con el destinatario")
    void uploadsFiles() throws Exception {
        when(handler.sendVoice(eq(1L), eq(2L), any())).thenReturn(new ChatMediaDto(6L, 1L, 2L, MediaKind.VOICE, null, false, true, NOW));
        when(handler.sendPhotoOnce(eq(1L), eq(2L), any())).thenReturn(new ChatMediaDto(7L, 1L, 2L, MediaKind.PHOTO_ONCE, null, false, true, NOW));

        mockMvc.perform(multipart("/api/v1/chat-extras/voice").file(new MockMultipartFile("file", "v.webm", "audio/webm", PNG))
                        .param("recipientId", "2").header("X-Student-Id", 1))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.kind").value("VOICE"));
        mockMvc.perform(multipart("/api/v1/chat-extras/photos").file(new MockMultipartFile("file", "p.png", "image/png", PNG))
                        .param("recipientId", "2").header("X-Student-Id", 1))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.kind").value("PHOTO_ONCE"));
    }

    @Test
    @DisplayName("Abrir la foto devuelve los bytes sin cache y la segunda vez da 409; sin permiso 403")
    void opensPhotoOnce() throws Exception {
        when(handler.openPhoto(7L, 2L)).thenReturn(new ChatExtrasHandler.OpenedPhoto(PNG, "image/png"))
                .thenThrow(new PhotoAlreadyViewedException());
        when(handler.openPhoto(7L, 1L)).thenThrow(new ChatNotAllowedException("no"));

        mockMvc.perform(post("/api/v1/chat-extras/media/7/open").header("X-Student-Id", 2))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().bytes(PNG));
        mockMvc.perform(post("/api/v1/chat-extras/media/7/open").header("X-Student-Id", 2)).andExpect(status().isConflict());
        mockMvc.perform(post("/api/v1/chat-extras/media/7/open").header("X-Student-Id", 1)).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Escuchar una nota de voz, reaccionar y consultar reacciones")
    void audioAndReactions() throws Exception {
        when(handler.listen(6L, 2L)).thenReturn(new ChatExtrasHandler.AudioClip(PNG, "audio/webm"));
        when(handler.reactionsOf(ReactionTarget.MESSAGE, List.of(100L, 101L), 1L))
                .thenReturn(List.of(new ReactionDto(ReactionTarget.MESSAGE, 100L, 2L, "fire")));

        mockMvc.perform(get("/api/v1/chat-extras/media/6/audio").header("X-Student-Id", 2))
                .andExpect(status().isOk()).andExpect(content().contentType("audio/webm"));
        mockMvc.perform(put("/api/v1/chat-extras/reactions").header("X-Student-Id", 1).contentType(MediaType.APPLICATION_JSON)
                .content("{\"target\":\"MESSAGE\",\"targetId\":100,\"emoji\":\"like\"}")).andExpect(status().isNoContent());
        verify(handler).react(ReactionTarget.MESSAGE, 100L, 1L, "like");
        mockMvc.perform(get("/api/v1/chat-extras/reactions").param("target", "MESSAGE").param("ids", "100,101").header("X-Student-Id", 1))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].emoji").value("fire"));
    }

    @Test
    @DisplayName("La conversacion lista los medios")
    void conversation() throws Exception {
        when(handler.conversation(1L, 2L)).thenReturn(List.of(STICKER));

        mockMvc.perform(get("/api/v1/chat-extras/conversations/2").header("X-Student-Id", 1))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(5));
    }
}
