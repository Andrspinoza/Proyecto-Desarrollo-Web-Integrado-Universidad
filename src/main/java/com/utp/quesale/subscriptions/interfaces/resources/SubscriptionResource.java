package com.utp.quesale.subscriptions.interfaces.resources;

import java.time.Instant;

public record SubscriptionResource(Long studentId, PlanResource plan, Instant startedAt, Instant endsAt, boolean autoRenew) {
}
