package com.utp.quesale.subscriptions.application.dtos;

import com.utp.quesale.subscriptions.domain.valueobjects.Plan;

import java.time.Instant;

public record SubscriptionDto(Long studentId, Plan plan, Instant startedAt, Instant endsAt, boolean autoRenew) {
}
