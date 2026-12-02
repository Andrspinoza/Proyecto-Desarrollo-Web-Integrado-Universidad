package com.utp.quesale.iam.domain.events;

import java.time.Instant;

public record StudentAccountDeletedEvent(Long studentId, Instant occurredAt) {
}
