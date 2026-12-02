package com.utp.quesale.moments.domain;

import com.utp.quesale.moments.domain.aggregates.MomentView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class MomentViewTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    @Test
    @DisplayName("Una vista nueva cuenta una vez")
    void firstViewCountsOnce() {
        MomentView view = MomentView.first(5L, 2L, NOW);

        assertEquals(1, view.getTimes());
        assertEquals(5L, view.getMomentId());
        assertEquals(2L, view.getViewerId());
    }

    @Test
    @DisplayName("Solo cuenta otra vez si pasaron diez minutos o más desde la última")
    void countsAgainAfterTenMinutes() {
        MomentView view = MomentView.first(5L, 2L, NOW);

        view.viewedAgain(NOW.plusSeconds(120));
        assertEquals(1, view.getTimes());

        view.viewedAgain(NOW.plusSeconds(120 + 600));
        assertEquals(2, view.getTimes());
        assertEquals(NOW.plusSeconds(720), view.getLastViewedAt());
    }

    @Test
    @DisplayName("Rechaza datos inválidos")
    void rejectsInvalidData() {
        assertThrows(IllegalArgumentException.class, () -> MomentView.first(0L, 2L, NOW));
        assertThrows(IllegalArgumentException.class, () -> MomentView.first(5L, null, NOW));
        assertThrows(IllegalArgumentException.class, () -> new MomentView(null, 5L, 2L, 0, NOW));
    }
}
