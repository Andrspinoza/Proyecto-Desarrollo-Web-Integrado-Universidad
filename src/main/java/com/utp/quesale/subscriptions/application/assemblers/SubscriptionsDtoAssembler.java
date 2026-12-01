package com.utp.quesale.subscriptions.application.assemblers;

import com.utp.quesale.subscriptions.application.dtos.SubscriptionDto;
import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;

public final class SubscriptionsDtoAssembler {
    private SubscriptionsDtoAssembler() {
    }

    public static SubscriptionDto toDto(Subscription subscription) {
        return new SubscriptionDto(subscription.getStudentId(), subscription.getPlan(),
                subscription.getStartedAt(), subscription.getEndsAt(),
                subscription.renewsAutomatically());
    }

    public static SubscriptionDto free(Long studentId) {
        return new SubscriptionDto(studentId, Plan.FREE, null, null, false);
    }
}
