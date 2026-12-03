package com.utp.quesale.presence.domain.model;

import java.time.Duration;
import java.time.Instant;

public record StudentPresence(Long studentId, Instant lastSeenAt) {
    public StudentPresence {
        if (studentId == null || studentId <= 0 || lastSeenAt == null) throw new IllegalArgumentException("Presence requires a student and timestamp");
    }

    public boolean onlineAt(Instant now) {
        return !lastSeenAt.isAfter(now) && lastSeenAt.isAfter(now.minus(Duration.ofMinutes(2)));
    }
}
