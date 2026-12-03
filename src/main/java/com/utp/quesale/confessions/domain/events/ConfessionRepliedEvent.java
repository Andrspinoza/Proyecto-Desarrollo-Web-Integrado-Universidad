package com.utp.quesale.confessions.domain.events;

import java.time.Instant;

public record ConfessionRepliedEvent(Long confessionId, Long authorId, Long replierId, Instant occurredAt) {
}
