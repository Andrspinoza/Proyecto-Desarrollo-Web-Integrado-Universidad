package com.utp.quesale.subscriptions.application;

import com.utp.quesale.subscriptions.application.commands.PayPremiumCommand;
import com.utp.quesale.subscriptions.application.commands.SubscribeCommand;
import com.utp.quesale.subscriptions.application.dtos.SubscriptionDto;
import com.utp.quesale.subscriptions.application.handlers.commands.PremiumPaymentCommandHandler;
import com.utp.quesale.subscriptions.application.handlers.commands.SubscriptionCommandHandler;
import com.utp.quesale.subscriptions.domain.aggregates.PremiumPayment;
import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.domain.exceptions.PaymentDeclinedException;
import com.utp.quesale.subscriptions.domain.exceptions.PaymentRequiredException;
import com.utp.quesale.subscriptions.domain.exceptions.PaymentsDisabledException;
import com.utp.quesale.subscriptions.domain.repositories.PremiumPaymentRepository;
import com.utp.quesale.subscriptions.domain.repositories.SubscriptionRepository;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PremiumPaymentCommandHandlerTest {
    private static final Instant NOW = Instant.parse("2026-11-30T12:00:00Z");
    private static final String TOKEN = "tkn_test_abc123";

    private final List<Subscription> subscriptions = new ArrayList<>();
    private final List<PremiumPayment> payments = new ArrayList<>();
    private final FakePaymentGateway gateway = new FakePaymentGateway(true);
    private SubscriptionRepository subscriptionRepository;
    private PremiumPaymentRepository paymentRepository;
    private PremiumPaymentCommandHandler handler;

    @BeforeEach
    void setUp() {
        subscriptionRepository = new SubscriptionRepository() {
            public Subscription save(Subscription subscription) {
                subscriptions.remove(subscription);
                subscriptions.add(subscription);
                return subscription;
            }

            public Optional<Subscription> findLatestByStudentId(Long studentId) {
                return subscriptions.stream().filter(s -> s.getStudentId().equals(studentId))
                        .max(Comparator.comparing(Subscription::getStartedAt));
            }
        };
        paymentRepository = new PremiumPaymentRepository() {
            public PremiumPayment save(PremiumPayment payment) {
                payments.add(payment);
                return payment;
            }

            public List<PremiumPayment> findByStudentId(Long studentId) {
                return payments.stream().filter(p -> p.getStudentId().equals(studentId)).toList();
            }
        };
        handler = handlerWith(gateway, NOW);
    }

    private PremiumPaymentCommandHandler handlerWith(FakePaymentGateway paymentGateway, Instant at) {
        return new PremiumPaymentCommandHandler(subscriptionRepository, paymentRepository, paymentGateway,
                Clock.fixed(at, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("Pagar Campus cobra S/ 4.90 en soles, guarda el pago y activa 30 días")
    void payingActivatesThirtyDays() {
        SubscriptionDto dto = handler.handle(new PayPremiumCommand(1L, Plan.CAMPUS, TOKEN, "ana@utp.edu.pe"));

        assertEquals(Plan.CAMPUS, dto.plan());
        assertEquals(NOW.plus(Subscription.PERIOD), dto.endsAt());
        assertEquals(490, gateway.charges().get(0).amountInCents());
        assertEquals("PEN", gateway.charges().get(0).currency());
        assertEquals(TOKEN, gateway.charges().get(0).sourceToken());
        assertEquals("chr_test_1", payments.get(0).getChargeId());
        assertEquals(490, payments.get(0).getAmountInCents());
    }

    @Test
    @DisplayName("Pagar otra vez con el plan activo suma 30 días más al vencimiento")
    void payingAgainExtendsTheActivePlan() {
        handler.handle(new PayPremiumCommand(1L, Plan.CAMPUS, TOKEN, "ana@utp.edu.pe"));

        SubscriptionDto renewed = handlerWith(gateway, NOW.plusSeconds(86_400))
                .handle(new PayPremiumCommand(1L, Plan.CAMPUS, "ype_test_xyz", "ana@utp.edu.pe"));

        assertEquals(NOW.plus(Subscription.PERIOD).plus(Subscription.PERIOD), renewed.endsAt());
        assertEquals(1, subscriptions.size());
        assertEquals(2, payments.size());
    }

    @Test
    @DisplayName("Un pago rechazado no activa nada ni guarda el pago")
    void declinedPaymentChangesNothing() {
        gateway.declineWith("Tu tarjeta no tiene fondos suficientes.");

        PaymentDeclinedException error = assertThrows(PaymentDeclinedException.class,
                () -> handler.handle(new PayPremiumCommand(1L, Plan.CAMPUS, TOKEN, "ana@utp.edu.pe")));

        assertEquals("Tu tarjeta no tiene fondos suficientes.", error.getMessage());
        assertTrue(subscriptions.isEmpty());
        assertTrue(payments.isEmpty());
    }

    @Test
    @DisplayName("No se puede pagar Gratis ni Campus Pro, que aún no está disponible")
    void onlyAvailablePaidPlansCanBePaid() {
        assertThrows(IllegalArgumentException.class,
                () -> handler.handle(new PayPremiumCommand(1L, Plan.FREE, TOKEN, "ana@utp.edu.pe")));
        assertThrows(IllegalArgumentException.class,
                () -> handler.handle(new PayPremiumCommand(1L, Plan.CAMPUS_PRO, TOKEN, "ana@utp.edu.pe")));
        assertTrue(gateway.charges().isEmpty());
    }

    @Test
    @DisplayName("Sin Culqi configurado el pago responde que no está disponible")
    void paymentsDisabledAreRejected() {
        assertThrows(PaymentsDisabledException.class, () -> handlerWith(new FakePaymentGateway(false), NOW)
                .handle(new PayPremiumCommand(1L, Plan.CAMPUS, TOKEN, "ana@utp.edu.pe")));
    }

    @Test
    @DisplayName("Un token inválido se rechaza antes de llamar a Culqi")
    void invalidTokenIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> handler.handle(new PayPremiumCommand(1L, Plan.CAMPUS, "hola", "ana@utp.edu.pe")));
        assertTrue(gateway.charges().isEmpty());
    }

    @Test
    @DisplayName("Con Culqi configurado ya no se puede activar un plan gratis por el camino simulado")
    void simulatedSubscriptionNeedsPaymentWhenCulqiIsConfigured() {
        SubscriptionCommandHandler simulated = new SubscriptionCommandHandler(subscriptionRepository, gateway,
                new FakeRecurringGateway(), Clock.fixed(NOW, ZoneOffset.UTC));

        assertThrows(PaymentRequiredException.class, () -> simulated.handle(new SubscribeCommand(1L, Plan.CAMPUS)));
    }
}
