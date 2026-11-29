package com.utp.quesale.subscriptions.domain.repositories;

import com.utp.quesale.subscriptions.domain.aggregates.Subscription;

import java.util.Optional;

public interface SubscriptionRepository {
    Subscription save(Subscription subscription);

    Optional<Subscription> findLatestByStudentId(Long studentId);
}
