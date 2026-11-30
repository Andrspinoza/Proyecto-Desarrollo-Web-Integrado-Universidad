package com.utp.quesale.communities.domain.aggregates;

import com.utp.quesale.communities.domain.events.CommunityChatMessageSentEvent;
import com.utp.quesale.shared.domain.model.aggregates.AbstractDomainAggregateRoot;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public class CommunityChatMessage extends AbstractDomainAggregateRoot<CommunityChatMessage> {

    public static final int CONTENT_MAX_LENGTH = 500;

    private final Long id;
    private final Long communityId;
    private final Long authorId;
    private final String content;
    private final Instant sentAt;

    public CommunityChatMessage(Long communityId, Long authorId, String content) {
        this(null, communityId, authorId, content, Instant.now());
    }

    public CommunityChatMessage(Long id, Long communityId, Long authorId, String content, Instant sentAt) {
        if (communityId == null) throw new IllegalArgumentException("Community id is required");
        if (authorId == null) throw new IllegalArgumentException("Author id is required");
        if (sentAt == null) throw new IllegalArgumentException("Sent at is required");
        this.id = id;
        this.communityId = communityId;
        this.authorId = authorId;
        this.content = validContent(content);
        this.sentAt = sentAt;
    }

    public void markAsSent(Collection<Long> recipientIds) {
        if (id == null) throw new IllegalStateException("Chat message must be saved before marking it as sent");
        registerDomainEvent(new CommunityChatMessageSentEvent(id, communityId, authorId, content, sentAt,
                List.copyOf(recipientIds)));
    }

    private static String validContent(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Chat message content is required");
        String trimmed = value.trim();
        if (trimmed.length() > CONTENT_MAX_LENGTH)
            throw new IllegalArgumentException("Chat message must be at most %d characters".formatted(CONTENT_MAX_LENGTH));
        return trimmed;
    }

    public Long getId() { return id; }
    public Long getCommunityId() { return communityId; }
    public Long getAuthorId() { return authorId; }
    public String getContent() { return content; }
    public Instant getSentAt() { return sentAt; }
}
