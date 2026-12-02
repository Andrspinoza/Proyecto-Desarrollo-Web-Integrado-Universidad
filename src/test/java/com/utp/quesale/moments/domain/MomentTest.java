package com.utp.quesale.moments.domain;

import com.utp.quesale.moments.domain.aggregates.Moment;
import com.utp.quesale.moments.domain.valueobjects.MomentPhoto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class MomentTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    @Test
    @DisplayName("Un momento de texto dura exactamente 24 horas")
    void textMomentExpiresAfterOneDay() {
        Moment moment = Moment.ofText(1L, "  Nos vemos en la biblioteca  ", NOW);

        assertEquals("Nos vemos en la biblioteca", moment.getText());
        assertFalse(moment.hasPhoto());
        assertEquals(NOW.plusSeconds(86_400), moment.getExpiresAt());
        assertTrue(moment.isActiveAt(NOW.plusSeconds(86_399)));
        assertFalse(moment.isActiveAt(NOW.plusSeconds(86_400)));
    }

    @Test
    @DisplayName("Un momento de foto admite pie opcional y marca que tiene foto")
    void photoMomentAllowsCaption() {
        assertTrue(Moment.ofPhoto(1L, null, NOW).hasPhoto());
        assertNull(Moment.ofPhoto(1L, "   ", NOW).getText());
        assertEquals("Hoy", Moment.ofPhoto(1L, "Hoy", NOW).getText());
    }

    @Test
    @DisplayName("Rechaza un momento vacío, un texto de más de 280 caracteres y un autor inválido")
    void rejectsInvalidMoments() {
        assertThrows(IllegalArgumentException.class, () -> Moment.ofText(1L, "   ", NOW));
        assertThrows(IllegalArgumentException.class, () -> Moment.ofText(1L, "a".repeat(281), NOW));
        assertDoesNotThrow(() -> Moment.ofText(1L, "a".repeat(280), NOW));
        assertThrows(IllegalArgumentException.class, () -> Moment.ofText(0L, "Hola", NOW));
        assertThrows(IllegalArgumentException.class, () -> new Moment(null, 1L, "Hola", false, NOW, NOW));
    }

    @Test
    @DisplayName("Solo su autor es el autor")
    void knowsItsAuthor() {
        Moment moment = Moment.ofText(1L, "Hola", NOW);

        assertTrue(moment.isAuthoredBy(1L));
        assertFalse(moment.isAuthoredBy(2L));
    }

    @Test
    @DisplayName("La foto se reconoce por sus bytes y se rechaza lo que no es imagen")
    void photoIsDetectedByContent() {
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0};
        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0};

        assertEquals("image/png", MomentPhoto.of(png).contentType());
        assertEquals("image/jpeg", MomentPhoto.of(jpeg).contentType());
        assertThrows(IllegalArgumentException.class, () -> MomentPhoto.of(new byte[]{1, 2, 3}));
        assertThrows(IllegalArgumentException.class, () -> MomentPhoto.of(new byte[0]));
        assertThrows(IllegalArgumentException.class, () -> new MomentPhoto("image/png", new byte[MomentPhoto.MAX_BYTES + 1]));
    }
}
