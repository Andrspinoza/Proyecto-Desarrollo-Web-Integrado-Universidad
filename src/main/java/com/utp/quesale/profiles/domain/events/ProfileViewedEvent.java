package com.utp.quesale.profiles.domain.events;

import java.time.Instant;

public record ProfileViewedEvent(Long viewerId, Long viewedId, Instant occurredAt) {
}
