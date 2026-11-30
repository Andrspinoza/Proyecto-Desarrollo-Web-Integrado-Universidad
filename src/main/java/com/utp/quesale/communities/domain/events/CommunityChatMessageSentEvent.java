package com.utp.quesale.communities.domain.events;

import java.time.Instant;
import java.util.List;

public record CommunityChatMessageSentEvent(Long messageId, Long communityId, Long authorId, String content,
                                            Instant sentAt, List<Long> recipientIds) {
}
