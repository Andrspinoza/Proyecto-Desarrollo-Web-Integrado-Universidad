package com.utp.quesale.subscriptions.domain.aggregates;

import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import com.utp.quesale.subscriptions.domain.valueobjects.SubscriptionStatus;

import java.time.Duration;
import java.time.Instant;

public class Subscription {
    public static final Duration PERIOD = Duration.ofDays(30);

    private final Long id;
    private final Long studentId;
    private final Plan plan;
    private SubscriptionStatus status;
    private final Instant startedAt;
    private Instant endsAt;
    private String recurringId;

    public Subscription(Long id, Long studentId, Plan plan, SubscriptionStatus status, Instant startedAt, Instant endsAt) {
        if (id != null && id <= 0) throw new IllegalArgumentException("Subscription id must be positive");
        if (studentId == null || studentId <= 0) throw new IllegalArgumentException("Student id must be positive");
        if (plan == null || !plan.isPaid()) throw new IllegalArgumentException("A subscription needs a paid plan");
        if (status == null) throw new IllegalArgumentException("Subscription status is required");
        if (startedAt == null || endsAt == null) throw new IllegalArgumentException("Subscription dates are required");
        if (endsAt.isBefore(startedAt)) throw new IllegalArgumentException("Subscription cannot end before it starts");
        this.id = id;
        this.studentId = studentId;
        this.plan = plan;
        this.status = status;
        this.startedAt = startedAt;
        this.endsAt = endsAt;
    }

    public Subscription(Long id, Long studentId, Plan plan, SubscriptionStatus status, Instant startedAt, Instant endsAt,
                        String recurringId) {
        this(id, studentId, plan, status, startedAt, endsAt);
        this.recurringId = recurringId;
    }

    public static Subscription start(Long studentId, Plan plan, Instant now) {
        if (now == null) throw new IllegalArgumentException("Start time is required");
        return new Subscription(null, studentId, plan, SubscriptionStatus.ACTIVE, now, now.plus(PERIOD));
    }

    public boolean isActiveAt(Instant now) {
        return status == SubscriptionStatus.ACTIVE && now.isBefore(endsAt);
    }

    public void extendOnePeriod(Instant now) {
        if (!isActiveAt(now)) throw new IllegalStateException("Only an active subscription can be extended");
        endsAt = endsAt.plus(PERIOD);
    }

    public void renewAutomaticallyWith(String gatewayId) {
        if (gatewayId == null || gatewayId.isBlank()) throw new IllegalArgumentException("Recurring id is required");
        recurringId = gatewayId;
    }

    public void renewUntil(Instant newEnd) {
        if (newEnd == null || !newEnd.isAfter(endsAt)) throw new IllegalArgumentException("The new end must be later");
        endsAt = newEnd;
    }

    public void stopRenewal() {
        recurringId = null;
    }

    public boolean renewsAutomatically() {
        return recurringId != null && status == SubscriptionStatus.ACTIVE;
    }

    public void cancel(Instant now) {
        if (!isActiveAt(now)) throw new IllegalStateException("The subscription is not active");
        status = SubscriptionStatus.CANCELLED;
        endsAt = now;
    }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public Plan getPlan() { return plan; }
    public SubscriptionStatus getStatus() { return status; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getEndsAt() { return endsAt; }
    public String getRecurringId() { return recurringId; }
}
