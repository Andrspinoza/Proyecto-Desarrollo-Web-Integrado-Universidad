package com.utp.quesale.profiles.domain.aggregates;

import java.time.Duration;
import java.time.Instant;

public class ProfileVisit {
    static final Duration SAME_VISIT = Duration.ofMinutes(10);

    private final Long id;
    private final Long viewerId;
    private final Long viewedId;
    private int times;
    private Instant lastViewedAt;

    public ProfileVisit(Long id, Long viewerId, Long viewedId, int times, Instant lastViewedAt) {
        if (viewerId == null || viewerId <= 0) throw new IllegalArgumentException("Viewer id must be positive");
        if (viewedId == null || viewedId <= 0) throw new IllegalArgumentException("Viewed id must be positive");
        if (viewerId.equals(viewedId)) throw new IllegalArgumentException("Own profile visits are not counted");
        if (times < 1) throw new IllegalArgumentException("A visit counts at least once");
        if (lastViewedAt == null) throw new IllegalArgumentException("Last viewed at is required");
        this.id = id;
        this.viewerId = viewerId;
        this.viewedId = viewedId;
        this.times = times;
        this.lastViewedAt = lastViewedAt;
    }

    public static ProfileVisit first(Long viewerId, Long viewedId, Instant now) {
        return new ProfileVisit(null, viewerId, viewedId, 1, now);
    }

    public void viewedAgain(Instant now) {
        if (Duration.between(lastViewedAt, now).compareTo(SAME_VISIT) >= 0) times++;
        lastViewedAt = now;
    }

    public Long getId() { return id; }
    public Long getViewerId() { return viewerId; }
    public Long getViewedId() { return viewedId; }
    public int getTimes() { return times; }
    public Instant getLastViewedAt() { return lastViewedAt; }
}
