package com.utp.quesale.moments.domain.aggregates;

import java.time.Duration;
import java.time.Instant;

public class Moment {
    public static final Duration LIFETIME = Duration.ofHours(24);
    public static final int MAX_TEXT_LENGTH = 280;

    private final Long id;
    private final Long authorId;
    private final String text;
    private final boolean withPhoto;
    private final Instant createdAt;
    private final Instant expiresAt;

    public Moment(Long id, Long authorId, String text, boolean withPhoto, Instant createdAt, Instant expiresAt) {
        if (authorId == null || authorId <= 0) throw new IllegalArgumentException("Author id must be positive");
        if (createdAt == null) throw new IllegalArgumentException("Created at is required");
        if (expiresAt == null || !expiresAt.isAfter(createdAt)) throw new IllegalArgumentException("A moment must expire after it is created");
        String clean = text == null || text.isBlank() ? null : text.strip();
        if (clean != null && clean.length() > MAX_TEXT_LENGTH)
            throw new IllegalArgumentException("A moment text has at most " + MAX_TEXT_LENGTH + " characters");
        if (clean == null && !withPhoto) throw new IllegalArgumentException("A moment needs a text or a photo");
        this.id = id;
        this.authorId = authorId;
        this.text = clean;
        this.withPhoto = withPhoto;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public static Moment ofText(Long authorId, String text, Instant now) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("A text moment needs a text");
        return new Moment(null, authorId, text, false, now, now.plus(LIFETIME));
    }

    public static Moment ofPhoto(Long authorId, String caption, Instant now) {
        return new Moment(null, authorId, caption, true, now, now.plus(LIFETIME));
    }

    public boolean isActiveAt(Instant now) {
        return now.isBefore(expiresAt);
    }

    public boolean isAuthoredBy(Long studentId) {
        return authorId.equals(studentId);
    }

    public Long getId() { return id; }
    public Long getAuthorId() { return authorId; }
    public String getText() { return text; }
    public boolean hasPhoto() { return withPhoto; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getExpiresAt() { return expiresAt; }
}
