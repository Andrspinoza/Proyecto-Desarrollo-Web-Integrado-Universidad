package com.utp.quesale.subscriptions.application.handlers.queries;

import com.utp.quesale.subscriptions.application.assemblers.SubscriptionsDtoAssembler;
import com.utp.quesale.subscriptions.application.dtos.SubscriptionDto;
import com.utp.quesale.subscriptions.application.queries.GetMySubscriptionQuery;
import com.utp.quesale.subscriptions.domain.repositories.SubscriptionRepository;
import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.domain.services.RecurringGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
@Transactional
public class GetMySubscriptionQueryHandler {
    static final Duration GRACE = Duration.ofDays(3);
    private final SubscriptionRepository repository;
    private final Clock clock;
    private final RecurringGateway recurring;

    public GetMySubscriptionQueryHandler(SubscriptionRepository repository, RecurringGateway recurring, Clock clock) {
        this.repository = repository;
        this.recurring = recurring;
        this.clock = clock;
    }

    public SubscriptionDto handle(GetMySubscriptionQuery query) {
        if (query.studentId() == null || query.studentId() <= 0)
            throw new IllegalArgumentException("Student id must be positive");
        Instant now = clock.instant();
        return repository.findLatestByStudentId(query.studentId())
                .map(subscription -> renewIfDue(subscription, now))
                .filter(subscription -> subscription.isActiveAt(now))
                .map(SubscriptionsDtoAssembler::toDto)
                .orElseGet(() -> SubscriptionsDtoAssembler.free(query.studentId()));
    }

    private Subscription renewIfDue(Subscription subscription, Instant now) {
        if (!subscription.renewsAutomatically() || subscription.isActiveAt(now)) return subscription;
        RecurringGateway.State state = recurring.state(subscription.getRecurringId());
        if (state.nextBilling().filter(next -> next.isAfter(now)).isPresent()) {
            subscription.renewUntil(state.nextBilling().get());
            return repository.save(subscription);
        }
        if (state.known() && subscription.getEndsAt().plus(GRACE).isBefore(now)) {
            subscription.stopRenewal();
            return repository.save(subscription);
        }
        return subscription;
    }
}
