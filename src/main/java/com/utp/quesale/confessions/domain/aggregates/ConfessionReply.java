package com.utp.quesale.confessions.domain.aggregates;

import com.utp.quesale.confessions.domain.services.ConfessionSafetyPolicy;
import com.utp.quesale.confessions.domain.valueobjects.ContentStatus;

import java.time.Instant;

public class ConfessionReply {
    public static final int MAX_TEXT = 300;

    private final Long id;
    private final Long confessionId;
    private final Long authorId;
    private final String text;
    private final boolean revealed;
    private ContentStatus status;
    private final Instant createdAt;

    public ConfessionReply(Long id, Long confessionId, Long authorId, String text, boolean revealed, ContentStatus status,
                           Instant createdAt) {
        if (confessionId == null || confessionId <= 0) throw new IllegalArgumentException("Confession id must be positive");
        if (authorId == null || authorId <= 0) throw new IllegalArgumentException("Author id must be positive");
        String clean = text == null ? "" : text.strip();
        if (clean.isEmpty() || clean.length() > MAX_TEXT)
            throw new IllegalArgumentException("The reply must have between 1 and " + MAX_TEXT + " characters");
        if (status == null || createdAt == null) throw new IllegalArgumentException("Status and date are required");
        this.id = id;
        this.confessionId = confessionId;
        this.authorId = authorId;
        this.text = clean;
        this.revealed = revealed;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static ConfessionReply write(Confession confession, Long authorId, String text, boolean reveal, Instant now) {
        if (reveal && !confession.isWrittenBy(authorId))
            throw new IllegalArgumentException("Only the author of the confession can reveal themselves");
        ConfessionReply reply = new ConfessionReply(null, confession.getId(), authorId, text, reveal, ContentStatus.ACTIVE, now);
        ConfessionSafetyPolicy.check(reply.text);
        return reply;
    }

    public void hide() {
        if (status == ContentStatus.ACTIVE) status = ContentStatus.HIDDEN;
    }

    public boolean isWrittenBy(Long studentId) {
        return authorId.equals(studentId);
    }

    public Long getId() { return id; }
    public Long getConfessionId() { return confessionId; }
    public Long getAuthorId() { return authorId; }
    public String getText() { return text; }
    public boolean isRevealed() { return revealed; }
    public ContentStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
