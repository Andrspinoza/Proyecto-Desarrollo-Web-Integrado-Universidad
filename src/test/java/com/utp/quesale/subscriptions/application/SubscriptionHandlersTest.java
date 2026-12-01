package com.utp.quesale.subscriptions.application;

import com.utp.quesale.subscriptions.application.acl.SubscriptionsContextFacadeImpl;
import com.utp.quesale.subscriptions.application.commands.CancelSubscriptionCommand;
import com.utp.quesale.subscriptions.application.commands.SubscribeCommand;
import com.utp.quesale.subscriptions.application.handlers.commands.SubscriptionCommandHandler;
import com.utp.quesale.subscriptions.application.handlers.queries.GetMySubscriptionQueryHandler;
import com.utp.quesale.subscriptions.application.queries.GetMySubscriptionQuery;
import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.domain.repositories.SubscriptionRepository;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SubscriptionHandlersTest {
    private static final Instant NOW = Instant.parse("2026-11-29T12:00:00Z");

    private final List<Subscription> saved = new ArrayList<>();
    private Instant now = NOW;
    private SubscriptionCommandHandler commands;
    private GetMySubscriptionQueryHandler queries;
    private SubscriptionsContextFacadeImpl facade;

    @BeforeEach
    void setUp() {
        SubscriptionRepository repository = new SubscriptionRepository() {
            public Subscription save(Subscription subscription) {
                saved.remove(subscription);
                saved.add(subscription);
                return subscription;
            }

            public Optional<Subscription> findLatestByStudentId(Long studentId) {
                return saved.stream().filter(item -> item.getStudentId().equals(studentId))
                        .max(Comparator.comparing(Subscription::getStartedAt));
            }
        };
        Clock clock = new Clock() {
            public ZoneId getZone() { return ZoneOffset.UTC; }
            public Clock withZone(ZoneId zone) { return this; }
            public Instant instant() { return now; }
        };
        commands = new SubscriptionCommandHandler(repository, new FakePaymentGateway(false), new FakeRecurringGateway(), clock);
        queries = new GetMySubscriptionQueryHandler(repository, new FakeRecurringGateway(), clock);
        facade = new SubscriptionsContextFacadeImpl(queries);
    }

    @Test
    @DisplayName("Sin suscripción el estudiante está en FREE con sus límites")
    void freeByDefault() {
        assertEquals(Plan.FREE, queries.handle(new GetMySubscriptionQuery(3L)).plan());
        assertFalse(facade.seesWhoLikesYou(3L));
        assertEquals(5, facade.dailyConnectionRequestLimit(3L));
        assertEquals(1, facade.activeOrganizedMeetupLimit(3L));
    }

    @Test
    @DisplayName("Suscribirse da el plan por 30 días y luego vuelve a FREE")
    void subscribeAndExpire() {
        commands.handle(new SubscribeCommand(3L, Plan.CAMPUS));
        assertEquals(Plan.CAMPUS, queries.handle(new GetMySubscriptionQuery(3L)).plan());
        assertTrue(facade.seesWhoLikesYou(3L));
        assertEquals(Plan.UNLIMITED, facade.dailyMeetupRequestLimit(3L));

        now = NOW.plus(Subscription.PERIOD);
        assertEquals(Plan.FREE, queries.handle(new GetMySubscriptionQuery(3L)).plan());
    }

    @Test
    @DisplayName("No se suscribe dos veces a la vez y cancelar vuelve a FREE")
    void cannotSubscribeTwiceAndCancelReturnsToFree() {
        commands.handle(new SubscribeCommand(3L, Plan.CAMPUS));
        assertThrows(IllegalStateException.class, () -> commands.handle(new SubscribeCommand(3L, Plan.CAMPUS_PRO)));

        now = NOW.plusSeconds(60);
        assertEquals(Plan.FREE, commands.handle(new CancelSubscriptionCommand(3L)).plan());
        assertEquals(Plan.FREE, queries.handle(new GetMySubscriptionQuery(3L)).plan());
        assertThrows(IllegalStateException.class, () -> commands.handle(new CancelSubscriptionCommand(3L)));

        now = NOW.plusSeconds(120);
        assertEquals(Plan.CAMPUS_PRO, commands.handle(new SubscribeCommand(3L, Plan.CAMPUS_PRO)).plan());
    }

    @Test
    @DisplayName("No se puede suscribir a FREE")
    void cannotSubscribeToFree() {
        assertThrows(IllegalArgumentException.class, () -> commands.handle(new SubscribeCommand(3L, Plan.FREE)));
    }
}
