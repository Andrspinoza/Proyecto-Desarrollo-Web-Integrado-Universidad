package com.utp.quesale.suggestions.domain;

import com.utp.quesale.suggestions.domain.aggregates.Suggestion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class SuggestionTest {
    private static final Instant NOW = Instant.parse("2026-12-03T18:00:00Z");

    @Test
    @DisplayName("Guarda el texto limpio, con o sin autor")
    void sends() {
        assertEquals("Agreguen modo oscuro", Suggestion.send(1L, "  Agreguen modo oscuro  ", NOW).getText());
        assertNull(Suggestion.send(null, "Sin sesión también", NOW).getAuthorId());
    }

    @Test
    @DisplayName("Rechaza textos vacíos, muy cortos o de más de 1000 caracteres")
    void rejectsInvalidText() {
        assertThrows(IllegalArgumentException.class, () -> Suggestion.send(1L, "   ", NOW));
        assertThrows(IllegalArgumentException.class, () -> Suggestion.send(1L, "hey", NOW));
        assertThrows(IllegalArgumentException.class, () -> Suggestion.send(1L, "a".repeat(1001), NOW));
        assertDoesNotThrow(() -> Suggestion.send(1L, "a".repeat(1000), NOW));
    }
}
