package com.utp.quesale.subscriptions.application;

import com.utp.quesale.subscriptions.application.commands.CancelSubscriptionCommand;
import com.utp.quesale.subscriptions.application.dtos.SubscriptionDto;
import com.utp.quesale.subscriptions.application.handlers.commands.RecurringSubscriptionCommandHandler;
import com.utp.quesale.subscriptions.application.handlers.commands.SubscriptionCommandHandler;
import com.utp.quesale.subscriptions.application.handlers.queries.GetMySubscriptionQueryHandler;
import com.utp.quesale.subscriptions.application.queries.GetMySubscriptionQuery;
import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.domain.repositories.SubscriptionRepository;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import com.utp.quesale.subscriptions.domain.valueobjects.RecurringRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RecurringSubscriptionTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    private final List<Subscription> saved = new ArrayList<>();
    private final FakeRecurringGateway gateway = new FakeRecurringGateway();
    private SubscriptionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new SubscriptionRepository() {
            public Subscription save(Subscription subscription) {
                saved.remove(subscription);
                saved.add(subscription);
                return subscription;
            }

            public Optional<Subscription> findLatestByStudentId(Long studentId) {
                return saved.stream().filter(s -> s.getStudentId().equals(studentId)).findFirst();
            }
        };
    }

    private static Clock at(Instant instant) {
        return Clock.fixed(instant, ZoneOffset.UTC);
    }

    private SubscriptionDto subscribe() {
        return new RecurringSubscriptionCommandHandler(repository, gateway, at(NOW)).handle(request("tkn_test_abc"));
    }

    private static RecurringRequest request(String token) {
        return new RecurringRequest(1L, Plan.CAMPUS, token, "ana@utp.edu.pe", "Ana", "Perez", "999888777",
                "Av. Arequipa 123", "Lima");
    }

    private SubscriptionDto mine(Instant instant) {
        return new GetMySubscriptionQueryHandler(repository, gateway, at(instant)).handle(new GetMySubscriptionQuery(1L));
    }

    @Test
    @DisplayName("Suscribirse crea el cobro mensual y activa Campus con renovación")
    void subscribingActivatesWithRenewal() {
        SubscriptionDto dto = subscribe();

        assertEquals(Plan.CAMPUS, dto.plan());
        assertTrue(dto.autoRenew());
        assertEquals(1, gateway.subscriptions().size());
        assertThrows(IllegalStateException.class, this::subscribe);
    }

    @Test
    @DisplayName("Al vencer, si Culqi ya programó el siguiente cobro, se extiende")
    void renewsWhenCulqiBilled() {
        subscribe();
        Instant due = NOW.plus(Subscription.PERIOD).plusSeconds(60);
        Instant next = due.plus(Duration.ofDays(30));
        gateway.billsNextAt(next);

        SubscriptionDto dto = mine(due);

        assertEquals(Plan.CAMPUS, dto.plan());
        assertEquals(next, dto.endsAt());
    }

    @Test
    @DisplayName("Sin respuesta de Culqi no se pierde la suscripción; sin cobro tras la gracia, se detiene")
    void keepsOrStopsRenewal() {
        subscribe();
        Instant afterGrace = NOW.plus(Subscription.PERIOD).plus(Duration.ofDays(4));

        assertEquals(Plan.FREE, mine(afterGrace).plan());
        assertTrue(saved.get(0).renewsAutomatically());

        gateway.billsNextAt(null);
        mine(afterGrace);
        assertFalse(saved.get(0).renewsAutomatically());
    }

    @Test
    @DisplayName("Cancelar una suscripción detiene el cobro y conserva el acceso hasta la fecha pagada")
    void cancelKeepsAccessUntilTheEnd() {
        subscribe();

        SubscriptionDto dto = new SubscriptionCommandHandler(repository, new FakePaymentGateway(true), gateway, at(NOW))
                .handle(new CancelSubscriptionCommand(1L));

        assertEquals(Plan.CAMPUS, dto.plan());
        assertFalse(dto.autoRenew());
        assertEquals(List.of("sxn_test_1"), gateway.cancelled());
        assertEquals(NOW.plus(Subscription.PERIOD), dto.endsAt());
    }

    @Test
    @DisplayName("La suscripción exige tarjeta: un token de Yape no sirve")
    void requiresCardToken() {
        assertThrows(IllegalArgumentException.class, () -> request("ype_test_abc"));
    }
}
