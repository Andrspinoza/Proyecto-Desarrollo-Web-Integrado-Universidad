package com.utp.quesale.subscriptions.application.handlers.commands;

import com.utp.quesale.subscriptions.domain.exceptions.PaymentRequiredException;
import com.utp.quesale.subscriptions.domain.services.PaymentGateway;
import com.utp.quesale.subscriptions.application.assemblers.SubscriptionsDtoAssembler;
import com.utp.quesale.subscriptions.application.commands.CancelSubscriptionCommand;
import com.utp.quesale.subscriptions.application.commands.SubscribeCommand;
import com.utp.quesale.subscriptions.application.dtos.SubscriptionDto;
import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.domain.repositories.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
public class SubscriptionCommandHandler {
    private final SubscriptionRepository repository;
    private final PaymentGateway gateway;
    private final Clock clock;

    public SubscriptionCommandHandler(SubscriptionRepository repository, PaymentGateway gateway, Clock clock) {
        this.repository = repository;
        this.gateway = gateway;
        this.clock = clock;
    }

    @Transactional
    public SubscriptionDto handle(SubscribeCommand command) {
        if (gateway.isEnabled()) throw new PaymentRequiredException();
        Instant now = clock.instant();
        repository.findLatestByStudentId(command.studentId())
                .filter(current -> current.isActiveAt(now))
                .ifPresent(current -> {
                    throw new IllegalStateException("The student already has an active subscription");
                });
        return SubscriptionsDtoAssembler.toDto(repository.save(Subscription.start(command.studentId(), command.plan(), now)));
    }

    @Transactional
    public SubscriptionDto handle(CancelSubscriptionCommand command) {
        Instant now = clock.instant();
        Subscription current = repository.findLatestByStudentId(command.studentId())
                .filter(subscription -> subscription.isActiveAt(now))
                .orElseThrow(() -> new IllegalStateException("The student has no active subscription"));
        current.cancel(now);
        repository.save(current);
        return SubscriptionsDtoAssembler.free(command.studentId());
    }
}
