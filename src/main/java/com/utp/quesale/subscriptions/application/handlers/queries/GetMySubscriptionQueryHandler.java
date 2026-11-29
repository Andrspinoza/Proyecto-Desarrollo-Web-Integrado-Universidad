package com.utp.quesale.subscriptions.application.handlers.queries;

import com.utp.quesale.subscriptions.application.assemblers.SubscriptionsDtoAssembler;
import com.utp.quesale.subscriptions.application.dtos.SubscriptionDto;
import com.utp.quesale.subscriptions.application.queries.GetMySubscriptionQuery;
import com.utp.quesale.subscriptions.domain.repositories.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class GetMySubscriptionQueryHandler {
    private final SubscriptionRepository repository;
    private final Clock clock;

    public GetMySubscriptionQueryHandler(SubscriptionRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public SubscriptionDto handle(GetMySubscriptionQuery query) {
        if (query.studentId() == null || query.studentId() <= 0)
            throw new IllegalArgumentException("Student id must be positive");
        Instant now = clock.instant();
        return repository.findLatestByStudentId(query.studentId())
                .filter(subscription -> subscription.isActiveAt(now))
                .map(SubscriptionsDtoAssembler::toDto)
                .orElseGet(() -> SubscriptionsDtoAssembler.free(query.studentId()));
    }
}
