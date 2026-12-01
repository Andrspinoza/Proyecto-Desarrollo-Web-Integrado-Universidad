package com.utp.quesale.subscriptions.application.handlers.commands;

import com.utp.quesale.subscriptions.application.assemblers.SubscriptionsDtoAssembler;
import com.utp.quesale.subscriptions.application.dtos.SubscriptionDto;
import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.domain.repositories.SubscriptionRepository;
import com.utp.quesale.subscriptions.domain.services.RecurringGateway;
import com.utp.quesale.subscriptions.domain.valueobjects.RecurringRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
public class RecurringSubscriptionCommandHandler {
    private final SubscriptionRepository repository;
    private final RecurringGateway gateway;
    private final Clock clock;

    public RecurringSubscriptionCommandHandler(SubscriptionRepository repository, RecurringGateway gateway, Clock clock) {
        this.repository = repository;
        this.gateway = gateway;
        this.clock = clock;
    }

    @Transactional
    public SubscriptionDto handle(RecurringRequest request) {
        if (!request.plan().isAvailable()) throw new IllegalArgumentException("This plan is not available yet");
        Instant now = clock.instant();
        repository.findLatestByStudentId(request.studentId())
                .filter(current -> current.isActiveAt(now))
                .ifPresent(current -> {
                    throw new IllegalStateException("The student already has an active subscription");
                });
        String recurringId = gateway.subscribe(request);
        Subscription subscription = Subscription.start(request.studentId(), request.plan(), now);
        subscription.renewAutomaticallyWith(recurringId);
        return SubscriptionsDtoAssembler.toDto(repository.save(subscription));
    }
}
