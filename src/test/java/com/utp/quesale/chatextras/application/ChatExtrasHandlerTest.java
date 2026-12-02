package com.utp.quesale.chatextras.application;

import com.utp.quesale.chatextras.application.dtos.ChatExtraEvent;
import com.utp.quesale.chatextras.application.dtos.ChatMediaDto;
import com.utp.quesale.chatextras.application.dtos.ReactionDto;
import com.utp.quesale.chatextras.application.handlers.ChatExtrasHandler;
import com.utp.quesale.chatextras.application.services.ChatExtrasNotifier;
import com.utp.quesale.chatextras.domain.aggregates.ChatMedia;
import com.utp.quesale.chatextras.domain.aggregates.ChatReaction;
import com.utp.quesale.chatextras.domain.exceptions.ChatMediaNotFoundException;
import com.utp.quesale.chatextras.domain.exceptions.ChatNotAllowedException;
import com.utp.quesale.chatextras.domain.exceptions.PhotoAlreadyViewedException;
import com.utp.quesale.chatextras.domain.repositories.ChatMediaRepository;
import com.utp.quesale.chatextras.domain.repositories.ReactionRepository;
import com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget;
import com.utp.quesale.connections.interfaces.acl.ConnectionsContextFacade;
import com.utp.quesale.messaging.interfaces.acl.MessagingContextFacade;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureDisabledException;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatExtrasHandlerTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3};
    private static final byte[] WEBM = {0x1A, 0x45, (byte) 0xDF, (byte) 0xA3, 1, 2, 3, 4};

    private final Map<Long, ChatMedia> mediaStore = new LinkedHashMap<>();
    private final Map<Long, ChatReaction> reactionStore = new LinkedHashMap<>();
    private final List<String> sent = new ArrayList<>();
    private final ConnectionsContextFacade connections = mock(ConnectionsContextFacade.class);
    private final ModerationContextFacade moderation = mock(ModerationContextFacade.class);
    private final MessagingContextFacade messaging = mock(MessagingContextFacade.class);
    private boolean enabled = true;
    private long sequence = 0;

    private final FeatureFlags features = new FeatureFlags() {
        public boolean isEnabled(Feature feature) { return enabled; }
        public Map<String, Boolean> snapshot() { return Map.of(); }
    };
    private final ChatExtrasNotifier notifier = (studentId, event) -> sent.add(studentId + ":" + event.type());
    private ChatExtrasHandler handler;

    @BeforeEach
    void setUp() {
        when(connections.areConnected(anyLong(), anyLong())).thenReturn(true);
        when(messaging.participantsOf(100L)).thenReturn(Optional.of(Set.of(1L, 2L)));
        ChatMediaRepository media = new ChatMediaRepository() {
            public ChatMedia save(ChatMedia m) {
                ChatMedia saved = m.getId() != null ? m : new ChatMedia(++sequence, m.getSenderId(), m.getRecipientId(), m.getKind(),
                        m.getStickerCode(), m.getMimeType(), m.getData(), m.getSeenAt(), m.getCreatedAt());
                mediaStore.put(saved.getId(), saved);
                return saved;
            }
            public Optional<ChatMedia> findById(Long id) { return Optional.ofNullable(mediaStore.get(id)); }
            public Optional<ChatMedia> findByIdForUpdate(Long id) { return findById(id); }
            public List<ChatMedia> findBetween(Long a, Long b, int limit) {
                return mediaStore.values().stream().filter(m -> m.isParticipant(a) && m.isParticipant(b)).limit(limit).toList();
            }
        };
        ReactionRepository reactions = new ReactionRepository() {
            public ChatReaction save(ChatReaction r) {
                ChatReaction saved = r.getId() != null ? r : new ChatReaction(++sequence, r.getTarget(), r.getTargetId(),
                        r.getReactorId(), r.getEmoji(), r.getCreatedAt());
                reactionStore.put(saved.getId(), saved);
                return saved;
            }
            public Optional<ChatReaction> find(ReactionTarget t, Long id, Long reactor) {
                return reactionStore.values().stream().filter(r -> r.getTarget() == t && r.getTargetId().equals(id)
                        && r.getReactorId().equals(reactor)).findFirst();
            }
            public void delete(Long id) { reactionStore.remove(id); }
            public List<ChatReaction> findByTargets(ReactionTarget t, Collection<Long> ids) {
                return reactionStore.values().stream().filter(r -> r.getTarget() == t && ids.contains(r.getTargetId())).toList();
            }
        };
        handler = new ChatExtrasHandler(media, reactions, messaging, connections, moderation, notifier, features,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("Con la funcion apagada nada esta disponible")
    void offWhenDisabled() {
        enabled = false;

        assertThrows(FeatureDisabledException.class, () -> handler.sendSticker(1L, 2L, "fire"));
        assertThrows(FeatureDisabledException.class, () -> handler.conversation(1L, 2L));
        assertThrows(FeatureDisabledException.class, () -> handler.react(ReactionTarget.MESSAGE, 100L, 1L, "like"));
    }

    @Test
    @DisplayName("Solo se envia entre conexiones sin bloqueo y se avisa al destinatario por WebSocket")
    void sendRules() {
        when(connections.areConnected(1L, 3L)).thenReturn(false);
        when(moderation.isBlocked(1L, 4L)).thenReturn(true);

        assertThrows(ChatNotAllowedException.class, () -> handler.sendSticker(1L, 3L, "fire"));
        assertThrows(ChatNotAllowedException.class, () -> handler.sendVoice(1L, 4L, WEBM));
        assertThrows(IllegalArgumentException.class, () -> handler.sendSticker(1L, 1L, "fire"));
        ChatMediaDto sticker = handler.sendSticker(1L, 2L, "fire");
        ChatMediaDto voice = handler.sendVoice(1L, 2L, WEBM);

        assertTrue(sticker.mine());
        assertEquals("fire", sticker.stickerCode());
        assertNotNull(voice.id());
        assertEquals(List.of("2:MEDIA", "2:MEDIA"), sent);
        assertEquals(2, handler.conversation(2L, 1L).size());
        assertFalse(handler.conversation(2L, 1L).get(0).mine());
    }

    @Test
    @DisplayName("La nota de voz la escuchan los dos; un tercero no la encuentra")
    void listeningToVoice() {
        Long id = handler.sendVoice(1L, 2L, WEBM).id();

        assertArrayEquals(WEBM, handler.listen(id, 2L).data());
        assertEquals("audio/webm", handler.listen(id, 1L).mimeType());
        assertThrows(ChatMediaNotFoundException.class, () -> handler.listen(id, 3L));
        assertThrows(ChatMediaNotFoundException.class, () -> handler.listen(99L, 1L));
    }

    @Test
    @DisplayName("La foto de una sola vista se abre una vez, avisa al remitente y no vuelve a abrirse")
    void viewOncePhoto() {
        Long id = handler.sendPhotoOnce(1L, 2L, PNG).id();
        sent.clear();

        assertThrows(ChatNotAllowedException.class, () -> handler.openPhoto(id, 1L));
        assertThrows(ChatMediaNotFoundException.class, () -> handler.openPhoto(id, 3L));
        ChatExtrasHandler.OpenedPhoto photo = handler.openPhoto(id, 2L);

        assertArrayEquals(PNG, photo.data());
        assertEquals("image/png", photo.mimeType());
        assertEquals(List.of("1:MEDIA"), sent);
        assertThrows(PhotoAlreadyViewedException.class, () -> handler.openPhoto(id, 2L));
        assertTrue(handler.conversation(1L, 2L).get(0).seen());
    }

    @Test
    @DisplayName("Reaccionar a un mensaje: una por persona, se cambia, se quita al repetirla y solo participantes")
    void reactions() {
        handler.react(ReactionTarget.MESSAGE, 100L, 2L, "like");
        handler.react(ReactionTarget.MESSAGE, 100L, 2L, "fire");
        handler.react(ReactionTarget.MESSAGE, 100L, 1L, "love");

        List<ReactionDto> list = handler.reactionsOf(ReactionTarget.MESSAGE, List.of(100L), 1L);
        assertEquals(2, list.size());
        assertEquals("fire", list.stream().filter(r -> r.reactorId().equals(2L)).findFirst().orElseThrow().emoji());
        assertTrue(sent.contains("1:REACTION"));
        assertThrows(ChatMediaNotFoundException.class, () -> handler.react(ReactionTarget.MESSAGE, 100L, 3L, "like"));
        assertThrows(ChatMediaNotFoundException.class, () -> handler.react(ReactionTarget.MESSAGE, 555L, 1L, "like"));
        assertThrows(IllegalArgumentException.class, () -> handler.react(ReactionTarget.MESSAGE, 100L, 1L, "poop"));
        assertTrue(handler.reactionsOf(ReactionTarget.MESSAGE, List.of(100L), 3L).isEmpty());

        handler.react(ReactionTarget.MESSAGE, 100L, 2L, "fire");
        assertEquals(1, handler.reactionsOf(ReactionTarget.MESSAGE, List.of(100L), 1L).size());
    }

    @Test
    @DisplayName("Tambien se reacciona a un sticker o una nota de voz")
    void reactingToMedia() {
        Long id = handler.sendSticker(1L, 2L, "party").id();

        handler.react(ReactionTarget.MEDIA, id, 2L, "laugh");

        assertEquals(1, handler.reactionsOf(ReactionTarget.MEDIA, List.of(id), 1L).size());
        assertEquals("laugh", handler.reactionsOf(ReactionTarget.MEDIA, List.of(id), 2L).get(0).emoji());
    }
}
