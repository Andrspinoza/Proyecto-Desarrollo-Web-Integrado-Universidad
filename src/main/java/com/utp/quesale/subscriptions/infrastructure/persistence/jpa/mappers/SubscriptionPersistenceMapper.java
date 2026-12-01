package com.utp.quesale.subscriptions.infrastructure.persistence.jpa.mappers;

import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.infrastructure.persistence.jpa.entities.SubscriptionJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionPersistenceMapper {

    public Subscription toDomain(SubscriptionJpaEntity entity) {
        return new Subscription(entity.getId(), entity.getStudent().getId(), entity.getPlan(), entity.getStatus(),
                entity.getStartedAt(), entity.getEndsAt(), entity.getRecurringId());
    }

    public SubscriptionJpaEntity toEntity(Subscription subscription, StudentJpaEntity student) {
        SubscriptionJpaEntity entity = new SubscriptionJpaEntity();
        entity.setId(subscription.getId());
        entity.setStudent(student);
        entity.setPlan(subscription.getPlan());
        entity.setStatus(subscription.getStatus());
        entity.setStartedAt(subscription.getStartedAt());
        entity.setEndsAt(subscription.getEndsAt());
        entity.setRecurringId(subscription.getRecurringId());
        return entity;
    }
}
