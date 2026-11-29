package com.utp.quesale.subscriptions.domain;

import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import com.utp.quesale.subscriptions.domain.valueobjects.SubscriptionStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class SubscriptionTest {
    private static final Instant NOW = Instant.parse("2026-11-29T12:00:00Z");

    @Test
    @DisplayName("Una suscripción dura 30 días y está activa mientras no vence")
    void lastsThirtyDays() {
        Subscription subscription = Subscription.start(3L, Plan.CAMPUS, NOW);
        assertEquals(NOW.plus(Subscription.PERIOD), subscription.getEndsAt());
        assertTrue(subscription.isActiveAt(NOW.plusSeconds(60)));
        assertFalse(subscription.isActiveAt(subscription.getEndsAt()));
    }

    @Test
    @DisplayName("No se puede suscribir al plan gratuito")
    void freeIsNotASubscription() {
        assertThrows(IllegalArgumentException.class, () -> Subscription.start(3L, Plan.FREE, NOW));
        assertThrows(IllegalArgumentException.class, () -> Subscription.start(0L, Plan.CAMPUS, NOW));
    }

    @Test
    @DisplayName("Cancelar termina la suscripción en el acto y no se cancela dos veces")
    void cancelEndsNow() {
        Subscription subscription = Subscription.start(3L, Plan.CAMPUS_PRO, NOW);
        Instant later = NOW.plusSeconds(3600);
        subscription.cancel(later);
        assertEquals(SubscriptionStatus.CANCELLED, subscription.getStatus());
        assertEquals(later, subscription.getEndsAt());
        assertFalse(subscription.isActiveAt(later));
        assertThrows(IllegalStateException.class, () -> subscription.cancel(later));
    }

    @Test
    @DisplayName("Solo los planes de pago ven quién te dio interés y no tienen límites")
    void planLimits() {
        assertFalse(Plan.FREE.seesWhoLikesYou());
        assertEquals(5, Plan.FREE.getDailyConnectionRequests());
        assertTrue(Plan.CAMPUS.seesWhoLikesYou());
        assertEquals(Plan.UNLIMITED, Plan.CAMPUS.getDailyConnectionRequests());
    }
}
