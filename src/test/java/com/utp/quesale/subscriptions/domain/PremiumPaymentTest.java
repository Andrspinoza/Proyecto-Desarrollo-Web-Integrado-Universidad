package com.utp.quesale.subscriptions.domain;

import com.utp.quesale.subscriptions.domain.aggregates.PremiumPayment;
import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.domain.valueobjects.ChargeRequest;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PremiumPaymentTest {
    private static final Instant NOW = Instant.parse("2026-11-30T12:00:00Z");

    @Test
    @DisplayName("Campus cuesta S/ 5.00, se puede comprar y Campus Pro todavía no")
    void prices() {
        assertEquals(500, Plan.CAMPUS.priceInCents());
        assertTrue(Plan.CAMPUS.isAvailable());
        assertFalse(Plan.CAMPUS_PRO.isAvailable());
        assertFalse(Plan.FREE.isAvailable());
    }

    @Test
    @DisplayName("El pago guarda el precio del plan y exige un cargo")
    void paymentRecordsThePlanPrice() {
        PremiumPayment payment = PremiumPayment.record(1L, Plan.CAMPUS, "chr_test_1", NOW);

        assertEquals(500, payment.getAmountInCents());
        assertThrows(IllegalArgumentException.class, () -> PremiumPayment.record(1L, Plan.FREE, "chr_test_1", NOW));
        assertThrows(IllegalArgumentException.class, () -> PremiumPayment.record(1L, Plan.CAMPUS, " ", NOW));
    }

    @Test
    @DisplayName("Extender suma 30 días al vencimiento y no se puede extender uno vencido")
    void extendOnePeriod() {
        Subscription subscription = Subscription.start(1L, Plan.CAMPUS, NOW);

        subscription.extendOnePeriod(NOW.plusSeconds(60));

        assertEquals(NOW.plus(Subscription.PERIOD).plus(Subscription.PERIOD), subscription.getEndsAt());
        Subscription expired = Subscription.start(1L, Plan.CAMPUS, NOW);
        assertThrows(IllegalStateException.class, () -> expired.extendOnePeriod(NOW.plus(Subscription.PERIOD)));
    }

    @Test
    @DisplayName("Solo se aceptan tokens de tarjeta o Yape de Culqi")
    void chargeRequestValidatesToken() {
        assertDoesNotThrow(() -> new ChargeRequest(500, "PEN", "a@utp.edu.pe", "ype_test_abc", "x", 1L));
        assertThrows(IllegalArgumentException.class, () -> new ChargeRequest(500, "PEN", "a@utp.edu.pe", "crd_test_abc", "x", 1L));
        assertThrows(IllegalArgumentException.class, () -> new ChargeRequest(0, "PEN", "a@utp.edu.pe", "tkn_test_abc", "x", 1L));
    }
}
