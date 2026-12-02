package com.utp.quesale.chatextras.domain;

import com.utp.quesale.chatextras.domain.aggregates.ChatMedia;
import com.utp.quesale.chatextras.domain.aggregates.ChatReaction;
import com.utp.quesale.chatextras.domain.exceptions.ChatNotAllowedException;
import com.utp.quesale.chatextras.domain.exceptions.PhotoAlreadyViewedException;
import com.utp.quesale.chatextras.domain.valueobjects.MediaKind;
import com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ChatExtrasDomainTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3};
    private static final byte[] WEBM = {0x1A, 0x45, (byte) 0xDF, (byte) 0xA3, 1, 2, 3, 4};

    @Test
    @DisplayName("Un sticker solo puede ser del catalogo")
    void stickerMustBeInCatalog() {
        assertEquals(MediaKind.STICKER, ChatMedia.sticker(1L, 2L, "fire", NOW).getKind());
        assertThrows(IllegalArgumentException.class, () -> ChatMedia.sticker(1L, 2L, "inventado", NOW));
        assertThrows(IllegalArgumentException.class, () -> ChatMedia.sticker(1L, 1L, "fire", NOW));
    }

    @Test
    @DisplayName("La nota de voz se reconoce por sus bytes y la escuchan solo los dos participantes")
    void voiceNote() {
        ChatMedia voice = ChatMedia.voice(1L, 2L, WEBM, NOW);

        assertEquals("audio/webm", voice.getMimeType());
        assertArrayEquals(WEBM, voice.listen(2L));
        assertArrayEquals(WEBM, voice.listen(1L));
        assertThrows(ChatNotAllowedException.class, () -> voice.listen(3L));
        assertThrows(IllegalArgumentException.class, () -> ChatMedia.voice(1L, 2L, new byte[]{1, 2, 3, 4}, NOW));
        assertThrows(IllegalArgumentException.class, () -> ChatMedia.voice(1L, 2L, new byte[0], NOW));
        assertThrows(IllegalArgumentException.class, () -> ChatMedia.voice(1L, 2L, new byte[ChatMedia.MAX_BYTES + 1], NOW));
    }

    @Test
    @DisplayName("La foto de una sola vista la abre solo quien la recibe, una vez, y despues se borra")
    void viewOncePhoto() {
        ChatMedia photo = ChatMedia.photoOnce(1L, 2L, PNG, NOW);

        assertEquals("image/png", photo.getMimeType());
        assertThrows(ChatNotAllowedException.class, () -> photo.viewOnce(1L, NOW));
        assertThrows(ChatNotAllowedException.class, () -> photo.viewOnce(3L, NOW));
        assertArrayEquals(PNG, photo.viewOnce(2L, NOW.plusSeconds(5)));
        assertNull(photo.getData());
        assertEquals(NOW.plusSeconds(5), photo.getSeenAt());
        assertThrows(PhotoAlreadyViewedException.class, () -> photo.viewOnce(2L, NOW.plusSeconds(9)));
        assertThrows(IllegalStateException.class, () -> ChatMedia.sticker(1L, 2L, "fire", NOW).viewOnce(2L, NOW));
        assertThrows(IllegalArgumentException.class, () -> ChatMedia.photoOnce(1L, 2L, new byte[]{1, 2, 3}, NOW));
    }

    @Test
    @DisplayName("Solo hay seis reacciones disponibles y se puede cambiar de una a otra")
    void reactions() {
        ChatReaction reaction = new ChatReaction(null, ReactionTarget.MESSAGE, 5L, 1L, "like", NOW);

        assertEquals("fire", reaction.changedTo("fire", NOW.plusSeconds(1)).getEmoji());
        assertThrows(IllegalArgumentException.class, () -> new ChatReaction(null, ReactionTarget.MESSAGE, 5L, 1L, "poop", NOW));
        assertThrows(IllegalArgumentException.class, () -> new ChatReaction(null, ReactionTarget.MEDIA, 0L, 1L, "like", NOW));
        assertEquals(6, ChatReaction.EMOJIS.size());
    }
}
