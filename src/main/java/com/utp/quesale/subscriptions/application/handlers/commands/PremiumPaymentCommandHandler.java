package com.utp.quesale.subscriptions.application.handlers.commands;

import com.utp.quesale.subscriptions.application.assemblers.SubscriptionsDtoAssembler;
import com.utp.quesale.subscriptions.application.commands.PayPremiumCommand;
import com.utp.quesale.subscriptions.application.dtos.SubscriptionDto;
import com.utp.quesale.subscriptions.domain.aggregates.PremiumPayment;
import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.domain.exceptions.PaymentsDisabledException;
import com.utp.quesale.subscriptions.domain.repositories.PremiumPaymentRepository;
import com.utp.quesale.subscriptions.domain.repositories.SubscriptionRepository;
import com.utp.quesale.subscriptions.domain.services.PaymentGateway;
import com.utp.quesale.subscriptions.domain.valueobjects.ChargeRequest;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

@Service
public class PremiumPaymentCommandHandler {
    static final String CURRENCY = "PEN";

    private final SubscriptionRepository subscriptions;
    private final PremiumPaymentRepository payments;
    private final PaymentGateway gateway;
    private final Clock clock;

    public PremiumPaymentCommandHandler(SubscriptionRepository subscriptions, PremiumPaymentRepository payments,
                                        PaymentGateway gateway, Clock clock) {
        this.subscriptions = subscriptions;
        this.payments = payments;
        this.gateway = gateway;
        this.clock = clock;
    }

    @Transactional
    public SubscriptionDto handle(PayPremiumCommand command) {
        Plan plan = command.plan();
        if (plan == null || !plan.isPaid()) throw new IllegalArgumentException("A paid plan is required");
        if (!plan.isAvailable()) throw new IllegalArgumentException("This plan is not available yet");
        if (!gateway.isEnabled()) throw new PaymentsDisabledException();
        Instant now = clock.instant();
        Optional<Subscription> active = subscriptions.findLatestByStudentId(command.studentId())
                .filter(current -> current.isActiveAt(now));
        if (active.isPresent() && active.get().getPlan() != plan)
            throw new IllegalStateException("The student already has another active plan");

        String chargeId = gateway.charge(new ChargeRequest(plan.priceInCents(), CURRENCY, command.email(),
                command.paymentToken(), "¿Qué sale? " + plan.name() + " por 30 días", command.studentId()));
        payments.save(PremiumPayment.record(command.studentId(), plan, chargeId, now));

        Subscription subscription = active.orElse(null);
        if (subscription == null) subscription = Subscription.start(command.studentId(), plan, now);
        else subscription.extendOnePeriod(now);
        return SubscriptionsDtoAssembler.toDto(subscriptions.save(subscription));
    }
}
