package com.utp.quesale.suggestions.domain.aggregates;

import java.time.Instant;

public class Suggestion {
    public static final int MAX_TEXT = 1000;
    public static final int MIN_TEXT = 5;

    private final Long id;
    private final Long authorId;
    private final String text;
    private final Instant createdAt;

    public Suggestion(Long id, Long authorId, String text, Instant createdAt) {
        if (authorId != null && authorId <= 0) throw new IllegalArgumentException("Author id must be positive");
        String clean = text == null ? "" : text.strip();
        if (clean.length() < MIN_TEXT || clean.length() > MAX_TEXT)
            throw new IllegalArgumentException("The suggestion must have between " + MIN_TEXT + " and " + MAX_TEXT + " characters");
        if (createdAt == null) throw new IllegalArgumentException("The date is required");
        this.id = id;
        this.authorId = authorId;
        this.text = clean;
        this.createdAt = createdAt;
    }

    public static Suggestion send(Long authorId, String text, Instant now) {
        return new Suggestion(null, authorId, text, now);
    }

    public Long getId() { return id; }
    public Long getAuthorId() { return authorId; }
    public String getText() { return text; }
    public Instant getCreatedAt() { return createdAt; }
}
