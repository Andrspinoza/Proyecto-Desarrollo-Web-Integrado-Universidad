package com.utp.quesale.moments.domain.aggregates;

import java.time.Duration;
import java.time.Instant;

public class MomentView {
    static final Duration SAME_VIEW = Duration.ofMinutes(10);

    private final Long id;
    private final Long momentId;
    private final Long viewerId;
    private int times;
    private Instant lastViewedAt;

    public MomentView(Long id, Long momentId, Long viewerId, int times, Instant lastViewedAt) {
        if (momentId == null || momentId <= 0) throw new IllegalArgumentException("Moment id must be positive");
        if (viewerId == null || viewerId <= 0) throw new IllegalArgumentException("Viewer id must be positive");
        if (times < 1) throw new IllegalArgumentException("A view counts at least once");
        if (lastViewedAt == null) throw new IllegalArgumentException("Last viewed at is required");
        this.id = id;
        this.momentId = momentId;
        this.viewerId = viewerId;
        this.times = times;
        this.lastViewedAt = lastViewedAt;
    }

    public static MomentView first(Long momentId, Long viewerId, Instant now) {
        return new MomentView(null, momentId, viewerId, 1, now);
    }

    public void viewedAgain(Instant now) {
        if (Duration.between(lastViewedAt, now).compareTo(SAME_VIEW) >= 0) times++;
        lastViewedAt = now;
    }

    public Long getId() { return id; }
    public Long getMomentId() { return momentId; }
    public Long getViewerId() { return viewerId; }
    public int getTimes() { return times; }
    public Instant getLastViewedAt() { return lastViewedAt; }
}
