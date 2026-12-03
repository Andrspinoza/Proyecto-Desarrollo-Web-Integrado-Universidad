package com.utp.quesale.messaging.domain.events;

import java.time.Instant;

public record MessageDeletedEvent(Long messageId, Long senderId, Long recipientId, boolean leavesTrace, Instant occurredAt) {
}
