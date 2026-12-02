package com.utp.quesale.moments.interfaces;

import com.utp.quesale.moments.application.commands.DeleteMomentCommand;
import com.utp.quesale.moments.application.commands.PostMomentCommand;
import com.utp.quesale.moments.application.commands.RegisterMomentViewCommand;
import com.utp.quesale.moments.application.dtos.MomentDto;
import com.utp.quesale.moments.application.dtos.MomentViewersDto;
import com.utp.quesale.moments.application.handlers.commands.MomentCommandHandler;
import com.utp.quesale.moments.application.handlers.queries.GetMomentFeedQueryHandler;
import com.utp.quesale.moments.application.handlers.queries.GetMomentPhotoQueryHandler;
import com.utp.quesale.moments.application.handlers.queries.GetMomentViewersQueryHandler;
import com.utp.quesale.moments.application.queries.GetMomentFeedQuery;
import com.utp.quesale.moments.application.queries.GetMomentPhotoQuery;
import com.utp.quesale.moments.application.queries.GetMomentViewersQuery;
import com.utp.quesale.moments.domain.exceptions.MomentNotFoundException;
import com.utp.quesale.moments.domain.exceptions.MomentNotYoursException;
import com.utp.quesale.moments.domain.valueobjects.MomentPhoto;
import com.utp.quesale.moments.interfaces.controllers.MomentsController;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureDisabledException;
import com.utp.quesale.shared.interfaces.rest.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MomentsControllerTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 9};

    private final MomentCommandHandler commands = mock(MomentCommandHandler.class);
    private final GetMomentFeedQueryHandler feed = mock(GetMomentFeedQueryHandler.class);
    private final GetMomentViewersQueryHandler viewers = mock(GetMomentViewersQueryHandler.class);
    private final GetMomentPhotoQueryHandler photos = mock(GetMomentPhotoQueryHandler.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new MomentsController(commands, feed, viewers, photos))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST publica un texto y responde 201 con Location")
    void postsText() throws Exception {
        when(commands.post(any(PostMomentCommand.class))).thenReturn(5L);

        mockMvc.perform(multipart("/api/v1/moments").param("text", "Hola campus").header("X-Student-Id", 1))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/moments/5"));

        verify(commands).post(new PostMomentCommand(1L, "Hola campus", null));
    }

    @Test
    @DisplayName("POST con foto manda los bytes al comando")
    void postsPhoto() throws Exception {
        when(commands.post(any(PostMomentCommand.class))).thenReturn(6L);

        mockMvc.perform(multipart("/api/v1/moments")
                        .file(new MockMultipartFile("file", "a.png", "image/png", PNG))
                        .header("X-Student-Id", 1))
                .andExpect(status().isCreated());

        verify(commands).post(org.mockito.ArgumentMatchers.argThat(command ->
                command.authorId().equals(1L) && command.text() == null && java.util.Arrays.equals(command.photo(), PNG)));
    }

    @Test
    @DisplayName("GET lista el feed con las URLs de foto del momento y del autor")
    void listsFeed() throws Exception {
        when(feed.handle(new GetMomentFeedQuery(1L))).thenReturn(List.of(
                new MomentDto(5L, 2L, "Marco", "clave-autor", "Hola", true, NOW, NOW.plusSeconds(86_400), false, true, false),
                new MomentDto(6L, 3L, "Ana", null, "Texto", false, NOW, NOW.plusSeconds(86_400), false, false, true)));

        mockMvc.perform(get("/api/v1/moments").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].authorName").value("Marco"))
                .andExpect(jsonPath("$[0].authorPhotoUrl").value("/api/v1/photos/clave-autor"))
                .andExpect(jsonPath("$[0].photoUrl").value("/api/v1/moments/5/photo"))
                .andExpect(jsonPath("$[0].fromConnection").value(true))
                .andExpect(jsonPath("$[1].photoUrl").doesNotExist())
                .andExpect(jsonPath("$[1].seenByMe").value(true));
    }

    @Test
    @DisplayName("GET de la foto devuelve la imagen con su tipo")
    void downloadsPhoto() throws Exception {
        when(photos.handle(new GetMomentPhotoQuery(5L, 1L))).thenReturn(new MomentPhoto("image/png", PNG));

        mockMvc.perform(get("/api/v1/moments/5/photo").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(PNG));
    }

    @Test
    @DisplayName("POST de vista responde 204 y GET de quién la vio devuelve cantidades")
    void registersAndListsViews() throws Exception {
        when(viewers.handle(new GetMomentViewersQuery(5L, 1L))).thenReturn(new MomentViewersDto(1, 2,
                List.of(new MomentViewersDto.Viewer(2L, "Marco", "clave", 2, NOW))));

        mockMvc.perform(post("/api/v1/moments/5/views").header("X-Student-Id", 2)).andExpect(status().isNoContent());
        verify(commands).registerView(new RegisterMomentViewCommand(5L, 2L));

        mockMvc.perform(get("/api/v1/moments/5/viewers").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.people").value(1))
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.viewers[0].name").value("Marco"))
                .andExpect(jsonPath("$.viewers[0].photoUrl").value("/api/v1/photos/clave"))
                .andExpect(jsonPath("$.viewers[0].times").value(2));
    }

    @Test
    @DisplayName("DELETE responde 204; un ajeno recibe 403, un inexistente 404 y la función apagada 404")
    void deletesAndMapsErrors() throws Exception {
        mockMvc.perform(delete("/api/v1/moments/5").header("X-Student-Id", 1)).andExpect(status().isNoContent());
        verify(commands).delete(new DeleteMomentCommand(5L, 1L));

        doThrow(new MomentNotYoursException(5L)).when(commands).delete(new DeleteMomentCommand(5L, 2L));
        mockMvc.perform(delete("/api/v1/moments/5").header("X-Student-Id", 2)).andExpect(status().isForbidden());

        doThrow(new MomentNotFoundException(9L)).when(commands).registerView(new RegisterMomentViewCommand(9L, 2L));
        mockMvc.perform(post("/api/v1/moments/9/views").header("X-Student-Id", 2)).andExpect(status().isNotFound());

        when(feed.handle(any(GetMomentFeedQuery.class))).thenThrow(new FeatureDisabledException(Feature.MOMENTS));
        mockMvc.perform(get("/api/v1/moments").header("X-Student-Id", 1)).andExpect(status().isNotFound());
    }
}
